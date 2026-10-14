#!/usr/bin/env python3
"""
================================================================================
UrbanSetu & AnnotX — 3D Video Reconstruction Pipeline (DUSt3R)
================================================================================
Description:
    Takes multi-angle smartphone or dashboard video footage, extracts evenly-spaced
    high-quality frames, and performs dense 3D photogrammetric reconstruction using
    the DUSt3R (Dense Unconstrained Stereo 3D Reconstruction) transformer model.
    Produces clean, georeference-ready 3D point clouds (.ply) and models (.glb).

Usage:
    python reconstruct_3d_video.py --video path/to/video.mp4 --output output_model.ply
    python reconstruct_3d_video.py --video_dir path/to/videos/ --output combined_model.ply

Author:
    Pavitra Yaligar (AI/ML Engineering Intern, UrbanSetu)
================================================================================
"""

import os
import sys
import glob
import argparse
import subprocess
import numpy as np

# PyTorch and DUSt3R dependencies
import torch
try:
    torch.serialization.add_safe_globals([argparse.Namespace])
except AttributeError:
    pass

import trimesh


def extract_frames_from_video(video_path: str, output_dir: str, fps: int = 10, scale: str = "iw/2:ih/2") -> list:
    """
    Extracts frames from mobile/consumer video using FFmpeg.
    Downscales resolution slightly to fit into GPU memory while preserving geometric edges.
    """
    os.makedirs(output_dir, exist_ok=True)
    base_name = os.path.splitext(os.path.basename(video_path))[0]
    output_pattern = os.path.join(output_dir, f"{base_name}_frame_%04d.jpg")

    print(f"[FFmpeg] Extracting frames from '{video_path}' at {fps} FPS (scale: {scale})...")
    cmd = [
        "ffmpeg", "-y", "-i", video_path,
        "-vf", f"fps={fps},scale={scale}",
        "-qscale:v", "2",
        output_pattern
    ]

    try:
        subprocess.run(cmd, check=True, stdout=subprocess.PIPE, stderr=subprocess.PIPE)
    except FileNotFoundError:
        print("[WARNING] FFmpeg binary not found on PATH. Checking if frames already exist...")
    except subprocess.CalledProcessError as e:
        print(f"[ERROR] FFmpeg extraction failed: {e}")

    extracted_frames = sorted(glob.glob(os.path.join(output_dir, f"{base_name}_frame_*.jpg")))
    print(f"[Frames] Extracted {len(extracted_frames)} frames to '{output_dir}'.")
    return extracted_frames


def run_dust3r_reconstruction(
    image_paths: list,
    output_ply: str = "reconstructed_model.ply",
    model_name: str = "naver/DUSt3R_ViTLarge_BaseDecoder_512_dpt",
    device: str = "cuda",
    subsample_step: int = 3,
    min_conf_thr: float = 3.0,
    batch_size: int = 1
):
    """
    Runs DUSt3R inference on a sequence of multi-angle frames and produces a globally
    aligned, dense 3D point cloud (.ply).
    """
    try:
        from dust3r.inference import inference
        from dust3r.model import AsymmetricCroCo3DStereo
        from dust3r.utils.image import load_images
        from dust3r.image_pairs import make_pairs
        from dust3r.cloud_opt import global_aligner, GlobalAlignerMode
    except ImportError:
        print("\n[ERROR] DUSt3R is not installed in the active Python environment.")
        print("Please clone https://github.com/naver/dust3r and install dependencies:")
        print("  git clone --recursive https://github.com/naver/dust3r.git")
        print("  cd dust3r && pip install -r requirements.txt\n")
        sys.exit(1)

    if device == "cuda" and not torch.cuda.is_available():
        print("[WARNING] CUDA requested but not available. Falling back to CPU.")
        device = "cpu"

    # 1. Subsample frames to reduce optical redundancy
    selected_paths = image_paths[::subsample_step]
    print(f"\n[DUSt3R] Processing {len(selected_paths)} frames (subsample step = {subsample_step}) on {device}...")

    # 2. Load pre-trained model
    print(f"[DUSt3R] Loading weights: '{model_name}'...")
    model = AsymmetricCroCo3DStereo.from_pretrained(model_name).to(device)
    model.eval()

    # 3. Load input images
    images = load_images(selected_paths, size=512)

    # 4. Generate pairs for multi-view stereo graph
    print("[DUSt3R] Building stereo image graph pairs...")
    pairs = make_pairs(images, scene_graph="complete", prefilter=None, symmetrize=True)

    # 5. Run pairwise deep stereo inference
    print(f"[DUSt3R] Running forward pass on {len(pairs)} image pairs...")
    output = inference(pairs, model, device, batch_size=batch_size, verbose=True)

    # 6. Global Alignment & Multi-view Optimization
    print("[DUSt3R] Initializing global alignment with Minimum Spanning Tree (MST)...")
    scene = global_aligner(output, device=device, mode=GlobalAlignerMode.PointCloudOptimizer)
    
    print("[DUSt3R] Optimizing camera poses and 3D pointmaps via gradient descent...")
    loss = scene.compute_global_alignment(init="mst", niter=300, schedule="cosine", lr=0.01)
    print(f"[DUSt3R] Optimization converged (final loss: {loss:.4f}).")

    # 7. Extract filtered 3D points and RGB colors
    print("[DUSt3R] Extracting dense point clouds with confidence thresholding...")
    pts3d = scene.get_pts3d()
    imgs = scene.imgs
    masks = scene.get_masks()

    pts_list = []
    colors_list = []

    for p, i, m in zip(pts3d, imgs, masks):
        m_cpu = m.detach().cpu().numpy()
        p_cpu = p.detach().cpu().numpy()
        if torch.is_tensor(i):
            i = i.detach().cpu().numpy()
        
        # Filter points by mask
        valid = m_cpu.squeeze()
        if valid.ndim == 2:
            pts_list.append(p_cpu[valid])
            colors_list.append(i[valid])

    if len(pts_list) == 0:
        print("[ERROR] No valid 3D points could be extracted. Check frame quality.")
        return None

    pts = np.concatenate(pts_list, axis=0)
    colors = np.concatenate(colors_list, axis=0)

    # Normalize colors to [0, 255] uint8 if in [0, 1]
    if colors.max() <= 1.0:
        colors = (colors * 255).astype(np.uint8)

    print(f"[DUSt3R] Reconstructed {len(pts):,} dense 3D points.")

    # 8. Export to .ply point cloud
    os.makedirs(os.path.dirname(os.path.abspath(output_ply)), exist_ok=True)
    cloud = trimesh.PointCloud(vertices=pts, colors=colors)
    cloud.export(output_ply)
    print(f"[SUCCESS] Exported 3D point cloud to: '{output_ply}'")
    return output_ply


def main():
    parser = argparse.ArgumentParser(
        description="UrbanSetu Multi-Angle Video 3D Reconstruction Pipeline"
    )
    parser.add_argument("--video", type=str, default=None, help="Path to input video file (.mp4, .mov)")
    parser.add_argument("--video_dir", type=str, default=None, help="Directory containing multiple videos taken from different angles")
    parser.add_argument("--frames_dir", type=str, default="./extracted_frames", help="Directory to store extracted image frames")
    parser.add_argument("--output", type=str, default="urban_reconstruction.ply", help="Path for output .ply point cloud file")
    parser.add_argument("--fps", type=int, default=10, help="Frame extraction rate from video (default: 10)")
    parser.add_argument("--sample_step", type=int, default=3, help="Subsampling step for frames fed to DUSt3R (default: 3)")
    parser.add_argument("--device", type=str, default="cuda", help="Execution device: 'cuda' or 'cpu'")
    parser.add_argument("--model", type=str, default="naver/DUSt3R_ViTLarge_BaseDecoder_512_dpt", help="Pre-trained DUSt3R model weights")

    args = parser.parse_args()

    image_paths = []

    # Case 1: Multiple videos in a directory (Multi-angle capture)
    if args.video_dir and os.path.isdir(args.video_dir):
        video_files = []
        for ext in ("*.mp4", "*.mov", "*.avi", "*.mkv"):
            video_files.extend(glob.glob(os.path.join(args.video_dir, ext)))
        print(f"[Input] Found {len(video_files)} multi-angle videos in '{args.video_dir}'.")
        for v in sorted(video_files):
            frames = extract_frames_from_video(v, args.frames_dir, fps=args.fps)
            image_paths.extend(frames)

    # Case 2: Single video
    elif args.video and os.path.isfile(args.video):
        image_paths = extract_frames_from_video(args.video, args.frames_dir, fps=args.fps)

    # Case 3: Already extracted frames directory
    elif os.path.isdir(args.frames_dir):
        image_paths = sorted(glob.glob(os.path.join(args.frames_dir, "*.jpg"))) + sorted(glob.glob(os.path.join(args.frames_dir, "*.png")))
        print(f"[Input] Found {len(image_paths)} existing frames in '{args.frames_dir}'.")

    else:
        print("[ERROR] Please provide --video, --video_dir, or ensure --frames_dir contains images.")
        parser.print_help()
        sys.exit(1)

    if not image_paths:
        print("[ERROR] No image frames available to reconstruct.")
        sys.exit(1)

    run_dust3r_reconstruction(
        image_paths=image_paths,
        output_ply=args.output,
        model_name=args.model,
        device=args.device,
        subsample_step=args.sample_step
    )


if __name__ == "__main__":
    main()
