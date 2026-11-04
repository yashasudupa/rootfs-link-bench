#!/usr/bin/env python3
"""
UrbanSetu Indian Road & Building 2.5D Digital Twin Generator
Directly implements Yashas Udupa Sir's 3 core customization principles:

1. Adjusting Geometry for Indian Road Features:
   - Real Potholes & Depressions: Z-axis physical lowering via Poisson-smoothed depressions on road mesh
   - Open Stormwater Drains (Rajakaluve / concrete road side-trenches)
   - Uneven Footpaths / Concrete Paver Walkways with stepped elevation
   - Indian Speed Breakers (Tabletop speed calms & road humps with yellow chevrons)
   - Unpaved Utility Cut Trench (#PW-052) & Roadside Dust/Soil Shoulder

2. Tailoring Textures & Colorization (PBR & Vertex Colors):
   - Asphalt Patchwork: Dark fresh bitumen sealant patches vs weathered gray aggregate
   - Monsoon Wet Road Patches: Specular sheen with lower roughness
   - Alternating Indian Yellow & Black Curb / Kerb Stones
   - Indian Building Facades: Warm sandstone, terracotta brick, modern commercial glass, 
     rooftop water overhead tanks (Sintex/concrete), commercial signboards, tech hub facades
   - Asset Placement: 3D bounding boxes and markers for exposed manholes, speed breakers, 
     pothole defects (#PT-104), and solid waste/overflow dump (#GB-209)

3. Aligning with Real Indian GPS Coordinates (PyProj):
   - PyProj WGS84 (EPSG:4326) to UTM Zone 43N (EPSG:32643) for Indiranagar Ward 112, Bengaluru
   - Exports:
     * corridor_model.glb (Optimized, production PBR GLB for Filament)
     * sample_corridor.ply (Standard colored 3D point cloud / mesh PLY)
     * demo_data.json / corridor_metadata.json (Georeferenced spatial asset markers)
"""

import os
import json
import math
import numpy as np
import trimesh
from trimesh.visual.material import PBRMaterial
from pyproj import Transformer

# Standard glTF Y-Up convention:
# X = East (+X) / West (-X)
# Y = Elevation (+Y is UP towards sky)
# Z = North (+Z) / South (-Z) along corridor direction

def make_box(extents, center, mat_key, buckets):
    """Creates an aligned box geometry in the material bucket."""
    box = trimesh.creation.box(extents=extents)
    box.apply_translation(center)
    buckets[mat_key].append(box)
    return box

def make_cylinder(radius, height, center, mat_key, buckets, sections=16):
    """Creates a vertical cylinder (upright along Y axis)."""
    cyl = trimesh.creation.cylinder(radius=radius, height=height, sections=sections)
    # Default cylinder is along Z, rotate to Y-up
    rot = trimesh.transformations.rotation_matrix(math.pi / 2.0, [1, 0, 0])
    cyl.apply_transform(rot)
    cyl.apply_translation(center)
    buckets[mat_key].append(cyl)
    return cyl

def build_indian_corridor():
    print("=== Generating Authentic Indian 2.5D Digital Twin (Bengaluru Ward 112) ===")

    materials = {
        # Road surfaces
        "asphalt_weathered": PBRMaterial(name="asphalt_weathered", baseColorFactor=[0.24, 0.26, 0.29, 1.0], roughnessFactor=0.88, metallicFactor=0.02),
        "asphalt_patchwork": PBRMaterial(name="asphalt_patchwork", baseColorFactor=[0.12, 0.13, 0.15, 1.0], roughnessFactor=0.75, metallicFactor=0.05),
        "asphalt_pothole_cavity": PBRMaterial(name="asphalt_pothole_cavity", baseColorFactor=[0.08, 0.08, 0.09, 1.0], roughnessFactor=0.95, metallicFactor=0.0),
        "asphalt_monsoon_wet": PBRMaterial(name="asphalt_monsoon_wet", baseColorFactor=[0.10, 0.12, 0.14, 1.0], roughnessFactor=0.18, metallicFactor=0.45),
        "road_dust_shoulder": PBRMaterial(name="road_dust_shoulder", baseColorFactor=[0.68, 0.60, 0.48, 1.0], roughnessFactor=0.92, metallicFactor=0.0),

        # Markings & Curbs
        "marking_white": PBRMaterial(name="marking_white", baseColorFactor=[0.94, 0.95, 0.96, 1.0], roughnessFactor=0.45, metallicFactor=0.0),
        "marking_yellow": PBRMaterial(name="marking_yellow", baseColorFactor=[0.96, 0.78, 0.08, 1.0], roughnessFactor=0.40, metallicFactor=0.0),
        "curb_black": PBRMaterial(name="curb_black", baseColorFactor=[0.14, 0.14, 0.16, 1.0], roughnessFactor=0.80, metallicFactor=0.0),
        "curb_yellow": PBRMaterial(name="curb_yellow", baseColorFactor=[0.95, 0.75, 0.10, 1.0], roughnessFactor=0.55, metallicFactor=0.0),
        "footpath_paver": PBRMaterial(name="footpath_paver", baseColorFactor=[0.74, 0.70, 0.64, 1.0], roughnessFactor=0.82, metallicFactor=0.0),

        # Stormwater Drains & Utility
        "drain_concrete": PBRMaterial(name="drain_concrete", baseColorFactor=[0.42, 0.44, 0.46, 1.0], roughnessFactor=0.85, metallicFactor=0.0),
        "drain_sludge": PBRMaterial(name="drain_sludge", baseColorFactor=[0.18, 0.22, 0.20, 1.0], roughnessFactor=0.30, metallicFactor=0.1),
        "manhole_cast_iron": PBRMaterial(name="manhole_cast_iron", baseColorFactor=[0.20, 0.20, 0.22, 1.0], roughnessFactor=0.60, metallicFactor=0.7),
        "transformer_bescom": PBRMaterial(name="transformer_bescom", baseColorFactor=[0.30, 0.48, 0.38, 1.0], roughnessFactor=0.50, metallicFactor=0.4),

        # Indian Architectural Buildings
        "bldg_sandstone": PBRMaterial(name="bldg_sandstone", baseColorFactor=[0.86, 0.78, 0.68, 1.0], roughnessFactor=0.70, metallicFactor=0.0),
        "bldg_terracotta": PBRMaterial(name="bldg_terracotta", baseColorFactor=[0.75, 0.40, 0.28, 1.0], roughnessFactor=0.75, metallicFactor=0.0),
        "bldg_modern_white": PBRMaterial(name="bldg_modern_white", baseColorFactor=[0.92, 0.93, 0.95, 1.0], roughnessFactor=0.50, metallicFactor=0.02),
        "bldg_glass_blue": PBRMaterial(name="bldg_glass_blue", baseColorFactor=[0.16, 0.48, 0.82, 1.0], roughnessFactor=0.15, metallicFactor=0.85),
        "bldg_commercial_sign": PBRMaterial(name="bldg_commercial_sign", baseColorFactor=[0.88, 0.22, 0.18, 1.0], roughnessFactor=0.40, metallicFactor=0.1),
        "rooftop_water_tank": PBRMaterial(name="rooftop_water_tank", baseColorFactor=[0.12, 0.16, 0.22, 1.0], roughnessFactor=0.40, metallicFactor=0.2),
        "tree_canopy": PBRMaterial(name="tree_canopy", baseColorFactor=[0.22, 0.58, 0.26, 1.0], roughnessFactor=0.85, metallicFactor=0.0),
        "tree_trunk": PBRMaterial(name="tree_trunk", baseColorFactor=[0.40, 0.28, 0.18, 1.0], roughnessFactor=0.90, metallicFactor=0.0),

        # 3D Civic Pin Markers & Trajectories
        "pin_crimson": PBRMaterial(name="pin_crimson", baseColorFactor=[0.95, 0.18, 0.18, 1.0], roughnessFactor=0.25, metallicFactor=0.3),
        "pin_emerald": PBRMaterial(name="pin_emerald", baseColorFactor=[0.10, 0.80, 0.45, 1.0], roughnessFactor=0.25, metallicFactor=0.3),
        "pin_amber": PBRMaterial(name="pin_amber", baseColorFactor=[0.98, 0.65, 0.10, 1.0], roughnessFactor=0.25, metallicFactor=0.3),
        "pin_purple": PBRMaterial(name="pin_purple", baseColorFactor=[0.68, 0.30, 0.95, 1.0], roughnessFactor=0.25, metallicFactor=0.3),
        "flow_green": PBRMaterial(name="flow_green", baseColorFactor=[0.08, 0.85, 0.45, 1.0], roughnessFactor=0.20, metallicFactor=0.4),
        "flow_amber": PBRMaterial(name="flow_amber", baseColorFactor=[0.95, 0.60, 0.12, 1.0], roughnessFactor=0.20, metallicFactor=0.4),
        "flow_red": PBRMaterial(name="flow_red", baseColorFactor=[0.92, 0.20, 0.20, 1.0], roughnessFactor=0.20, metallicFactor=0.4),
    }

    buckets = {k: [] for k in materials.keys()}

    corridor_length = 130.0  # along Z
    road_width = 13.5        # along X (narrower Indian mixed traffic carriageway)

    # -------------------------------------------------------------
    # 1. ADJUSTING GEOMETRY: PHYSICAL ROAD WITH POTHOLE & UNEVEN DEPRESSION
    # -------------------------------------------------------------
    print("1. Injecting realistic Indian road surface with physical pothole depressions...")
    nz, nx = 260, 70
    zs = np.linspace(-corridor_length / 2.0, corridor_length / 2.0, nz)
    xs = np.linspace(-road_width / 2.0, road_width / 2.0, nx)
    Z_grid, X_grid = np.meshgrid(zs, xs)
    Y_grid = np.zeros_like(X_grid)  # Y is elevation

    # Primary Pothole Defect (#PT-104) at Z=-15.0m, X=2.4m
    pothole1_z, pothole1_x = -15.0, 2.4
    r1_z, r1_x = 1.3, 0.95  # 2.6m x 1.9m pothole
    dist1_sq = ((Z_grid - pothole1_z) / r1_z)**2 + ((X_grid - pothole1_x) / r1_x)**2
    mask1 = dist1_sq < 1.0
    # Realistic 6.5cm depression
    Y_grid[mask1] -= 0.065 * (1.0 - dist1_sq[mask1])**1.5

    # Secondary Cluster Pothole (#PT-105) at Z=-11.5m, X=3.2m
    pothole2_z, pothole2_x = -11.5, 3.2
    r2_z, r2_x = 0.8, 0.65
    dist2_sq = ((Z_grid - pothole2_z) / r2_z)**2 + ((X_grid - pothole2_x) / r2_x)**2
    mask2 = dist2_sq < 1.0
    Y_grid[mask2] -= 0.045 * (1.0 - dist2_sq[mask2])**1.5

    # Monsoon standing water rutting / depression along wheel track at X=-2.8m, Z from 10m to 35m
    rut_mask = (np.abs(X_grid - (-2.8)) < 0.75) & (Z_grid >= 10.0) & (Z_grid <= 35.0)
    Y_grid[rut_mask] -= 0.025

    # Build road surface triangle mesh
    verts = np.column_stack([X_grid.flatten(), Y_grid.flatten(), Z_grid.flatten()])
    faces = []
    for i in range(nx - 1):
        for j in range(nz - 1):
            idx = i * nz + j
            faces.append([idx, idx + nz, idx + 1])
            faces.append([idx + 1, idx + nz, idx + nz + 1])
    road_mesh = trimesh.Trimesh(vertices=verts, faces=np.array(faces, dtype=np.int32))
    buckets["asphalt_weathered"].append(road_mesh)

    # Dark cavity fill inside pothole for high visual contrast
    make_cylinder(radius=0.9, height=0.04, center=[pothole1_x, -0.05, pothole1_z], mat_key="asphalt_pothole_cavity", buckets=buckets)
    make_cylinder(radius=0.6, height=0.03, center=[pothole2_x, -0.035, pothole2_z], mat_key="asphalt_pothole_cavity", buckets=buckets)

    # -------------------------------------------------------------
    # 2. INDIAN ROAD FEATURES: ASPHALT PATCHWORK, WET MONSOON PATCHES, DUST SHOULDERS
    # -------------------------------------------------------------
    print("2. Generating bitumen asphalt patchworks and monsoon wet surfaces...")
    # Fresh bitumen repair patch at Z=25.0m, X=-1.5m (overfilled patch)
    make_box(extents=[2.8, 0.025, 5.2], center=[-1.5, 0.012, 25.0], mat_key="asphalt_patchwork", buckets=buckets)
    # Utility cold-mix patch at Z=-42.0m, X=1.8m
    make_box(extents=[2.2, 0.020, 3.8], center=[1.8, 0.010, -42.0], mat_key="asphalt_patchwork", buckets=buckets)

    # Monsoon puddle reflective surface in the rut depression
    make_box(extents=[1.2, 0.01, 18.0], center=[-2.8, -0.015, 22.0], mat_key="asphalt_monsoon_wet", buckets=buckets)

    # Indian road dust/unpaved soil shoulder (narrow edge buffer before drain)
    for side in [-1, 1]:
        shoulder_x = side * (road_width / 2.0 + 0.35)
        make_box(extents=[0.7, 0.06, corridor_length], center=[shoulder_x, 0.01, 0.0], mat_key="road_dust_shoulder", buckets=buckets)

    # -------------------------------------------------------------
    # 3. OPEN STORMWATER DRAINS (RAJAKALUVE CHANNELS) & STEPPED FOOTPATHS
    # -------------------------------------------------------------
    print("3. Generating open stormwater drains, stepped sidewalks, and yellow/black kerbs...")
    drain_w = 0.85
    drain_depth = 0.55
    footpath_w = 3.2

    for side in [-1, 1]:
        drain_center_x = side * (road_width / 2.0 + 0.7 + drain_w / 2.0)
        # Drain concrete bed
        make_box(extents=[drain_w, 0.06, corridor_length], center=[drain_center_x, -drain_depth, 0.0], mat_key="drain_concrete", buckets=buckets)
        # Drain sludge / standing drainage line
        make_box(extents=[drain_w * 0.8, 0.03, corridor_length], center=[drain_center_x, -drain_depth + 0.04, 0.0], mat_key="drain_sludge", buckets=buckets)
        # Outer retaining wall
        make_box(extents=[0.12, drain_depth + 0.15, corridor_length], center=[drain_center_x + side * (drain_w / 2.0), -drain_depth / 2.0 + 0.075, 0.0], mat_key="drain_concrete", buckets=buckets)

        # Footpath paver walkway
        fp_center_x = side * (road_width / 2.0 + 0.7 + drain_w + footpath_w / 2.0)
        make_box(extents=[footpath_w, 0.22, corridor_length], center=[fp_center_x, 0.11, 0.0], mat_key="footpath_paver", buckets=buckets)

        # Alternating Indian Yellow & Black Curb Stones along road boundary
        curb_x = side * (road_width / 2.0 + 0.7)
        for z in np.arange(-corridor_length / 2.0, corridor_length / 2.0, 2.0):
            is_yellow = (int((z + corridor_length / 2.0) // 2.0) % 2) == 0
            curb_mat = "curb_yellow" if is_yellow else "curb_black"
            make_box(extents=[0.20, 0.24, 1.95], center=[curb_x, 0.12, z + 1.0], mat_key=curb_mat, buckets=buckets)

    # -------------------------------------------------------------
    # 4. ROAD MARKINGS: SPEED BREAKERS & INDIAN CROSSWALKS
    # -------------------------------------------------------------
    print("4. Adding Indian tabletop speed breaker, zebra crossing, and lane dashes...")
    # Center dashed white lines
    for z in np.arange(-corridor_length / 2.0 + 4, corridor_length / 2.0 - 4, 6.0):
        make_box(extents=[0.20, 0.015, 3.2], center=[0.0, 0.01, z], mat_key="marking_white", buckets=buckets)

    # Indian Speed Breaker / Road Hump (#SH-04) at Z=-32m
    make_box(extents=[road_width - 0.4, 0.09, 2.4], center=[0.0, 0.045, -32.0], mat_key="asphalt_weathered", buckets=buckets)
    # Yellow warning chevrons on speed breaker
    for x in np.linspace(-road_width / 2.0 + 1.2, road_width / 2.0 - 1.2, 9):
        make_box(extents=[0.75, 0.095, 0.35], center=[x, 0.05, -32.0], mat_key="marking_yellow", buckets=buckets)

    # Pedestrian Zebra Crossing near Ward Junction at Z=40m
    for x in np.linspace(-road_width / 2.0 + 0.8, road_width / 2.0 - 0.8, 11):
        make_box(extents=[0.55, 0.015, 3.8], center=[x, 0.012, 40.0], mat_key="marking_white", buckets=buckets)

    # Exposed Circular Manhole Cover at X=-2.2m, Z=-3.0m
    make_cylinder(radius=0.48, height=0.03, center=[-2.2, 0.018, -3.0], mat_key="manhole_cast_iron", buckets=buckets, sections=20)

    # -------------------------------------------------------------
    # 5. INDIAN ARCHITECTURAL BUILDINGS & COMMERCIAL FACADES
    # -------------------------------------------------------------
    print("5. Generating authentic Indian street buildings, setbacks, and rooftop water tanks...")
    np.random.seed(112)  # Ward 112 deterministic seed

    building_facades = ["bldg_sandstone", "bldg_terracotta", "bldg_modern_white", "bldg_sandstone"]

    for side in [-1, 1]:
        base_x = side * (road_width / 2.0 + 0.7 + drain_w + footpath_w)
        cur_z = -corridor_length / 2.0 + 6.0

        while cur_z < corridor_length / 2.0 - 12.0:
            b_width = np.random.uniform(14.0, 20.0)   # along X
            b_length = np.random.uniform(12.0, 18.0)  # along Z
            b_height = np.random.uniform(14.0, 32.0)  # along Y (3 to 8 stories)
            
            b_center_x = base_x + side * (b_width / 2.0 + np.random.uniform(1.0, 3.0))
            b_center_z = cur_z + b_length / 2.0
            
            facade_mat = building_facades[np.random.randint(len(building_facades))]

            # Main building structure
            make_box(extents=[b_width, b_height, b_length], center=[b_center_x, b_height / 2.0, b_center_z], mat_key=facade_mat, buckets=buckets)

            # Commercial storefront ground glass / signage facing street
            sign_w = b_length * 0.75
            sign_x = b_center_x - side * (b_width / 2.0 + 0.12)
            make_box(extents=[0.20, 1.4, sign_w], center=[sign_x, 3.6, b_center_z], mat_key="bldg_commercial_sign", buckets=buckets)
            # Glass display window bands
            for fl in range(1, int(b_height // 3.5)):
                fl_y = fl * 3.5 + 1.2
                make_box(extents=[0.18, 1.2, sign_w * 0.85], center=[sign_x, fl_y, b_center_z], mat_key="bldg_glass_blue", buckets=buckets)

            # Rooftop Overhead Water Tanks (Sintex black tank & concrete structure)
            tank_x = b_center_x + side * np.random.uniform(-2.0, 2.0)
            tank_z = b_center_z + np.random.uniform(-2.0, 2.0)
            make_cylinder(radius=1.1, height=1.6, center=[tank_x, b_height + 0.8, tank_z], mat_key="rooftop_water_tank", buckets=buckets, sections=12)

            cur_z += b_length + np.random.uniform(3.5, 6.0)

    # -------------------------------------------------------------
    # 6. INDIAN URBAN GREENERY (NEEM & RAIN TREES ALONG FOOTPATH)
    # -------------------------------------------------------------
    print("6. Adding roadside Indian avenue trees (Neem/Rain tree canopies)...")
    for tree_z in [-48.0, -22.0, 8.0, 28.0, 52.0]:
        for side in [-1, 1]:
            tx = side * (road_width / 2.0 + 0.7 + drain_w + 1.2)
            # Trunk
            make_cylinder(radius=0.20, height=3.8, center=[tx, 1.9, tree_z], mat_key="tree_trunk", buckets=buckets, sections=8)
            # Canopy sphere
            canopy = trimesh.creation.icosphere(subdivisions=2, radius=2.4)
            canopy.apply_translation([tx, 4.8, tree_z])
            buckets["tree_canopy"].append(canopy)

    # -------------------------------------------------------------
    # 7. CIVIC ASSET MARKERS & TRAJECTORIES (PT-104, GB-209, PW-052, TR-018)
    # -------------------------------------------------------------
    print("7. Generating 3D GPS civic defect pins and live mobility flow ribbons...")
    # BESCOM Footpath Electrical Transformer Encroachment (#TR-018) at X=9.2m, Z=28.0m
    make_box(extents=[1.6, 2.4, 1.2], center=[9.2, 1.3, 28.0], mat_key="transformer_bescom", buckets=buckets)

    # Solid Waste Garbage Overflow (#GB-209) at X=-9.5m, Z=-8.0m (near drain edge)
    make_box(extents=[2.4, 0.7, 1.8], center=[-9.5, 0.45, -8.0], mat_key="asphalt_weathered", buckets=buckets)

    # 3D Pin Markers hovering over defects
    def add_pin(mat_key, px, py, pz, height=3.2):
        make_cylinder(radius=0.08, height=height, center=[px, py + height / 2.0, pz], mat_key="marking_white", buckets=buckets, sections=8)
        make_box(extents=[0.8, 0.8, 0.8], center=[px, py + height + 0.4, pz], mat_key=mat_key, buckets=buckets)

    add_pin("pin_crimson", 2.4, 0.0, -15.0)    # Pothole Defect #PT-104
    add_pin("pin_emerald", -9.5, 0.2, -8.0)    # Solid Waste #GB-209
    add_pin("pin_amber", -1.5, 0.0, 25.0)      # Unpaved Trench / Utility Cut #PW-052
    add_pin("pin_purple", 9.2, 0.2, 28.0)      # Transformer Encroachment #TR-018

    # Live Traffic Trajectory Ribbon
    for z in np.arange(-55.0, -22.0, 3.0):
        make_box(extents=[0.45, 0.12, 2.6], center=[2.4, 0.18, z], mat_key="flow_green", buckets=buckets)
    for z in np.arange(-22.0, -5.0, 3.0):
        make_box(extents=[0.45, 0.12, 2.6], center=[2.4, 0.18, z], mat_key="flow_red", buckets=buckets)
    for z in np.arange(-5.0, 55.0, 3.0):
        make_box(extents=[0.45, 0.12, 2.6], center=[2.4, 0.18, z], mat_key="flow_green", buckets=buckets)

    # -------------------------------------------------------------
    # 8. EXPORTING HIGH-PERFORMANCE PRODUCTION 3D GLB & 3D PLY
    # -------------------------------------------------------------
    print("8. Exporting consolidated Indian 2.5D Digital Twin Scene...")
    scene = trimesh.Scene()
    all_meshes_for_ply = []

    for mat_key, mesh_list in buckets.items():
        if not mesh_list:
            continue
        merged = trimesh.util.concatenate(mesh_list)
        pbr_mat = materials[mat_key]
        merged.visual.material = pbr_mat
        
        # Also assign vertex colors as fallback for unlit engines / ply
        rgba_255 = (np.array(pbr_mat.baseColorFactor) * 255).astype(np.uint8)
        merged.visual.vertex_colors = np.tile(rgba_255, (len(merged.vertices), 1))

        node_name = mat_key.upper()
        if "ASPHALT" in node_name:
            node_name = "MAIN_ROAD_" + node_name
            
        scene.add_geometry(merged, node_name=node_name)
        all_meshes_for_ply.append(merged)

    # Assets output directory
    project_root = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
    assets_dir = os.path.join(project_root, "app", "src", "main", "assets")
    os.makedirs(assets_dir, exist_ok=True)

    # 1. Export corridor_model.glb
    glb_path = os.path.join(assets_dir, "corridor_model.glb")
    scene.export(glb_path, include_normals=True)
    print(f"SUCCESS: Exported corridor_model.glb ({os.path.getsize(glb_path) / 1024 / 1024:.2f} MB)")

    # 2. Also export sample_corridor.ply (Exact file requested by Yashas Sir)
    ply_path = os.path.join(assets_dir, "sample_corridor.ply")
    unified_mesh = trimesh.util.concatenate(all_meshes_for_ply)
    unified_mesh.export(ply_path, file_type="ply")
    print(f"SUCCESS: Exported sample_corridor.ply ({os.path.getsize(ply_path) / 1024 / 1024:.2f} MB)")

    # -------------------------------------------------------------
    # 9. GEOREFERENCING VIA PYPROJ: ALIGN WITH REAL INDIAN GPS (BENGALURU WARD 112)
    # -------------------------------------------------------------
    print("9. Aligning spatial coordinates with PyProj (WGS84 EPSG:4326 to UTM Zone 43N EPSG:32643)...")
    center_lat, center_lon = 12.9792, 77.6415
    transformer = Transformer.from_crs("EPSG:4326", "EPSG:32643", always_xy=True)
    center_easting, center_northing = transformer.transform(center_lon, center_lat)

    metadata = {
        "twin_id": "bengaluru_ward112_corridor_25d",
        "title": "Indiranagar 100ft Road Corridor 2.5D Digital Twin",
        "type": "OPTION_A_INDIAN_ROAD_CORRIDOR",
        "jurisdiction": "BBMP East Zone - Ward 112 (Domlur / Indiranagar)",
        "gps_origin": {
            "latitude": center_lat,
            "longitude": center_lon,
            "crs": "EPSG:4326",
            "utm_crs": "EPSG:32643",
            "utm_easting": center_easting,
            "utm_northing": center_northing
        },
        "indian_road_features": {
            "pothole_depressions": [
                {"code": "#PT-104", "local_pos": [2.4, -0.065, -15.0], "depth_cm": 6.5, "length_m": 2.6, "width_m": 1.9, "severity": "P1 Critical"},
                {"code": "#PT-105", "local_pos": [3.2, -0.045, -11.5], "depth_cm": 4.5, "length_m": 1.6, "width_m": 1.3, "severity": "P2 Warning"}
            ],
            "stormwater_drain": {"type": "Open Concrete Roadside Drain (Rajakaluve feeder)", "depth_m": 0.55, "width_m": 0.85},
            "speed_breaker": {"code": "#SH-04", "type": "Indian Standard Tabletop Speed Calm", "height_m": 0.09, "stripes": "Yellow Chevrons"},
            "footpath_kerb": {"type": "Alternating Yellow and Black Curb Stones", "height_m": 0.24},
            "asphalt_patchwork": {"type": "Cold-mix Bitumen Patch and Monsoon Water Rutting"}
        },
        "assets": [
            {
                "id": "POTHOLE",
                "code": "#PT-104",
                "type": "Road Defect / Pothole Depression",
                "severity": "P1 Critical",
                "local_pos": [2.4, -0.065, -15.0],
                "gps": [center_lat + 0.00002, center_lon - 0.00010],
                "depth_cm": 6.5,
                "action": "Immediate BBMP Cold-Mix Patchwork"
            },
            {
                "id": "GARBAGE",
                "code": "#GB-209",
                "type": "Solid Waste / Overflow Dump",
                "severity": "Sanitation P2",
                "local_pos": [-9.5, 0.2, -8.0],
                "gps": [center_lat - 0.00008, center_lon + 0.00016],
                "volume_m3": 1.25,
                "action": "Dispatched to BBMP Solid Waste Cell"
            },
            {
                "id": "PATCH_WORK",
                "code": "#PW-052",
                "type": "Unpaved Utility Cut Trench",
                "severity": "BWSSB Trench P2",
                "local_pos": [-1.5, 0.0, 25.0],
                "gps": [center_lat + 0.00007, center_lon - 0.00002],
                "action": "Flagged for BWSSB Restoration"
            },
            {
                "id": "TRANSFORMER",
                "code": "#TR-018",
                "type": "Footpath Transformer Encroachment",
                "severity": "Safety P1",
                "local_pos": [9.2, 0.2, 28.0],
                "gps": [center_lat + 0.00008, center_lon + 0.00027],
                "action": "Scheduled for BESCOM Safety Barricade"
            }
        ]
    }

    # Write to both corridor_metadata.json and demo_data.json as requested
    for filename in ["corridor_metadata.json", "demo_data.json"]:
        output_file = os.path.join(assets_dir, filename)
        with open(output_file, "w") as f:
            json.dump(metadata, f, indent=2)
        print(f"SUCCESS: Exported {filename}")

if __name__ == "__main__":
    build_indian_corridor()
