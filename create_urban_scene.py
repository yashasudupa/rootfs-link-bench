import open3d as o3d
import numpy as np

geometries = []

# Load your reconstructed point cloud
pc = o3d.io.read_point_cloud("colmap/urban_reconstruction.ply")

# Center the reconstruction
if len(pc.points) > 0:
    center = pc.get_center()
    pc.translate(-center)

# Make reconstructed points larger
pc.paint_uniform_color([0.55, 0.65, 0.75])
geometries.append(pc)

# Helper function
def box(size, position, color):
    mesh = o3d.geometry.TriangleMesh.create_box(
        width=size[0],
        height=size[1],
        depth=size[2]
    )
    mesh.translate([
        position[0] - size[0] / 2,
        position[1],
        position[2] - size[2] / 2
    ])
    mesh.paint_uniform_color(color)
    mesh.compute_vertex_normals()
    return mesh

# ---------------- ROAD ----------------
road = box((24, 0.15, 14), (0, -1.5, 0), [0.12, 0.12, 0.12])
geometries.append(road)

# Road markings
for z in [-5, -2, 1, 4]:
    marking = box((1.5, 0.03, 0.12), (0, -1.32, z), [1, 1, 1])
    geometries.append(marking)

# ---------------- BUILDINGS ----------------
buildings = [
    ((5, 7, 5), (-8, -1.35, -3)),
    ((5, 9, 5), (-8, -1.35, 4)),
    ((5, 6, 5), (8, -1.35, -3)),
    ((5, 8, 5), (8, -1.35, 4)),
]

for size, pos in buildings:
    geometries.append(box(size, pos, [0.55, 0.60, 0.65]))

# ---------------- VEHICLES ----------------
vehicles = [
    (-3.5, -1.25, -2),
    (3.5, -1.25, 2),
    (0, -1.25, 5)
]

for x, y, z in vehicles:
    # vehicle body
    geometries.append(
        box((1.8, 0.7, 3.2), (x, y, z), [0.1, 0.35, 0.8])
    )

    # vehicle roof
    geometries.append(
        box((1.4, 0.45, 1.6), (x, y + 0.7, z), [0.2, 0.45, 0.9])
    )

# ---------------- POTHOLES ----------------
for x, z in [(-5, 0), (4, -4), (2, 6)]:
    pothole = o3d.geometry.TriangleMesh.create_cylinder(
        radius=0.7,
        height=0.08
    )
    pothole.translate([x, -1.39, z])
    pothole.paint_uniform_color([0.05, 0.05, 0.05])
    pothole.compute_vertex_normals()
    geometries.append(pothole)

# ---------------- LITTER ----------------
for x, z in [(-6, 3), (5, 1), (-2, -5), (6, -5)]:
    litter = o3d.geometry.TriangleMesh.create_box(
        width=0.35,
        height=0.25,
        depth=0.35
    )
    litter.translate([x, -1.25, z])
    litter.paint_uniform_color([0.7, 0.7, 0.7])
    litter.compute_vertex_normals()
    geometries.append(litter)

# ---------------- VIEW ----------------
o3d.visualization.draw_geometries(
    geometries,
    window_name="UrbanSetu - 3D Street Digital Twin",
    width=1280,
    height=720
)

print("UrbanSetu demo scene created successfully.")
print("Reconstruction points:", len(pc.points))
print("Scene objects: road + buildings + vehicles + potholes + litter")