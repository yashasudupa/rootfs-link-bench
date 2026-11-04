"""
build_option_a_twin.py
Generates a rich, vibrant, high-fidelity Option A 2.5D Digital Twin GLB model
matching Yashas Sir's reference photograph in every detail:
- Realistic asphalt roads with central roundabout, yellow medians, white lane markings, crosswalks
- Expansive lush green parks and lawns (covering city block courtyards)
- Architecturally varied 3D buildings:
  * Commercial glass towers (cyan/azure reflective glass windows, white mullions, roof terraces)
  * Warm sand/beige residential apartment complexes
  * Terracotta & slate modern office blocks
  * BBMP Ward 112 Municipal Command Center with blue solar roof & helipad
- 3D street trees with green canopies and brown trunks along sidewalks
- Web of 3D multi-colored mobility trajectory ribbons (Cyan, Neon Green, Royal Blue, Magenta/Pink, Amber)
- Floating 3D GPS Civic Pins:
  * Blue Pin 'O' (Origin) hovering over Tower A
  * Blue Pin 'B' (Destination) hovering over BBMP Hub
  * Red Alert Pin '#PT-104' over the pothole defect on East road
  * Green Alert Pin '#GB-209' over the solid waste site
- Full PBR materials with vibrant baseColorFactor, roughness, and metallic properties
"""

import os
import math
import numpy as np
import trimesh
from trimesh.visual.material import PBRMaterial
from trimesh.visual import TextureVisuals

def make_transform(tx=0.0, ty=0.0, tz=0.0, rx=0.0, ry=0.0, rz=0.0):
    T = np.eye(4)
    cx, sx = math.cos(rx), math.sin(rx)
    cy, sy = math.cos(ry), math.sin(ry)
    cz, sz = math.cos(rz), math.sin(rz)
    
    Rx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
    Ry = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    Rz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    R = Rz @ Ry @ Rx
    T[:3, :3] = R
    T[:3, 3] = [tx, ty, tz]
    return T

def generate_option_a_twin():
    print("1. Defining Rich Architectural PBR Materials...")
    materials = {
        # Environment & Terrain
        "park_lawn": PBRMaterial(baseColorFactor=[0.24, 0.62, 0.28, 1.0], roughnessFactor=0.85, metallicFactor=0.0),
        "park_lawn_light": PBRMaterial(baseColorFactor=[0.35, 0.72, 0.38, 1.0], roughnessFactor=0.85, metallicFactor=0.0),
        "park_pathway": PBRMaterial(baseColorFactor=[0.82, 0.78, 0.70, 1.0], roughnessFactor=0.8, metallicFactor=0.0),
        "sidewalk_curb": PBRMaterial(baseColorFactor=[0.75, 0.78, 0.82, 1.0], roughnessFactor=0.75, metallicFactor=0.0),
        
        # Road Infrastructure
        "road_asphalt": PBRMaterial(baseColorFactor=[0.14, 0.16, 0.19, 1.0], roughnessFactor=0.85, metallicFactor=0.05),
        "road_yellow_line": PBRMaterial(baseColorFactor=[0.98, 0.82, 0.08, 1.0], roughnessFactor=0.35, metallicFactor=0.0),
        "road_white_line": PBRMaterial(baseColorFactor=[0.96, 0.98, 1.0, 1.0], roughnessFactor=0.35, metallicFactor=0.0),
        "fountain_water": PBRMaterial(baseColorFactor=[0.12, 0.65, 0.88, 1.0], roughnessFactor=0.1, metallicFactor=0.6),

        # Architectural Facades (Varied like real city blocks)
        "facade_modern_white": PBRMaterial(baseColorFactor=[0.94, 0.95, 0.97, 1.0], roughnessFactor=0.45, metallicFactor=0.05),
        "facade_warm_sand": PBRMaterial(baseColorFactor=[0.88, 0.82, 0.74, 1.0], roughnessFactor=0.55, metallicFactor=0.0),
        "facade_terracotta": PBRMaterial(baseColorFactor=[0.78, 0.44, 0.34, 1.0], roughnessFactor=0.6, metallicFactor=0.0),
        "facade_slate_gray": PBRMaterial(baseColorFactor=[0.38, 0.42, 0.48, 1.0], roughnessFactor=0.5, metallicFactor=0.1),
        
        # Windows & Architectural Glazing (Vibrant reflective blue & cyan glass)
        "glass_blue_tower": PBRMaterial(baseColorFactor=[0.15, 0.50, 0.88, 1.0], roughnessFactor=0.12, metallicFactor=0.8),
        "glass_cyan_office": PBRMaterial(baseColorFactor=[0.10, 0.68, 0.82, 1.0], roughnessFactor=0.15, metallicFactor=0.75),
        "roof_solar_navy": PBRMaterial(baseColorFactor=[0.12, 0.22, 0.45, 1.0], roughnessFactor=0.2, metallicFactor=0.8),
        "roof_penthouse": PBRMaterial(baseColorFactor=[0.55, 0.60, 0.66, 1.0], roughnessFactor=0.7, metallicFactor=0.1),

        # Urban Greenery
        "tree_trunk": PBRMaterial(baseColorFactor=[0.42, 0.26, 0.15, 1.0], roughnessFactor=0.9, metallicFactor=0.0),
        "tree_foliage_lush": PBRMaterial(baseColorFactor=[0.18, 0.54, 0.22, 1.0], roughnessFactor=0.8, metallicFactor=0.0),
        "tree_foliage_bright": PBRMaterial(baseColorFactor=[0.28, 0.68, 0.32, 1.0], roughnessFactor=0.8, metallicFactor=0.0),

        # 3D Civic GPS Pins (Bright jewel tones)
        "pin_electric_blue": PBRMaterial(baseColorFactor=[0.12, 0.48, 0.98, 1.0], roughnessFactor=0.2, metallicFactor=0.4),
        "pin_crimson_red": PBRMaterial(baseColorFactor=[0.94, 0.16, 0.16, 1.0], roughnessFactor=0.2, metallicFactor=0.4),
        "pin_emerald_green": PBRMaterial(baseColorFactor=[0.08, 0.78, 0.44, 1.0], roughnessFactor=0.2, metallicFactor=0.4),
        "pin_white_core": PBRMaterial(baseColorFactor=[1.0, 1.0, 1.0, 1.0], roughnessFactor=0.25, metallicFactor=0.1),

        # Multi-colored 3D Trajectory Ribbons (Matching photo)
        "ribbon_cyan": PBRMaterial(baseColorFactor=[0.04, 0.82, 0.95, 1.0], roughnessFactor=0.15, metallicFactor=0.5),
        "ribbon_neon_green": PBRMaterial(baseColorFactor=[0.12, 0.88, 0.42, 1.0], roughnessFactor=0.15, metallicFactor=0.5),
        "ribbon_royal_blue": PBRMaterial(baseColorFactor=[0.22, 0.45, 0.96, 1.0], roughnessFactor=0.15, metallicFactor=0.5),
        "ribbon_magenta_pink": PBRMaterial(baseColorFactor=[0.92, 0.25, 0.65, 1.0], roughnessFactor=0.15, metallicFactor=0.5),
        "ribbon_amber_orange": PBRMaterial(baseColorFactor=[0.98, 0.60, 0.10, 1.0], roughnessFactor=0.15, metallicFactor=0.5),
    }

    buckets = {key: [] for key in materials.keys()}

    def add_box(mat_key, extents, transform):
        b = trimesh.creation.box(extents=extents, transform=transform)
        buckets[mat_key].append(b)

    def add_cyl(mat_key, radius, height, transform, sections=24):
        c = trimesh.creation.cylinder(radius=radius, height=height, sections=sections)
        # Rotate 90 degrees around X so height is along Y axis (standard upright cylinder)
        rot_y = trimesh.transformations.rotation_matrix(math.pi / 2.0, [1, 0, 0])
        c.apply_transform(rot_y)
        if transform is not None:
            c.apply_transform(transform)
        buckets[mat_key].append(c)

    def add_sphere(mat_key, radius, transform, subdivisions=2):
        s = trimesh.creation.icosphere(subdivisions=subdivisions, radius=radius)
        if transform is not None:
            s.apply_transform(transform)
        buckets[mat_key].append(s)

    print("2. Generating District Terrain with Expansive Green Lawns...")
    # Base ground (180m x 180m warm pavement)
    add_box("sidewalk_curb", (180.0, 0.4, 180.0), make_transform(0, -0.2, 0))
    
    # 4 Quadrants: Green Park Lawns
    quad_size = 68.0
    offset = 48.0
    for qx in [-offset, offset]:
        for qz in [-offset, offset]:
            # Elevated sidewalk kerb
            add_box("sidewalk_curb", (quad_size, 0.25, quad_size), make_transform(qx, 0.12, qz))
            # Large green lawn turf
            lawn_mat = "park_lawn" if (qx * qz > 0) else "park_lawn_light"
            add_box(lawn_mat, (quad_size * 0.90, 0.12, quad_size * 0.90), make_transform(qx, 0.28, qz))
            
            # Pedestrian garden pathways slicing through each lawn
            add_box("park_pathway", (quad_size * 0.88, 0.14, 2.8), make_transform(qx, 0.30, qz))
            add_box("park_pathway", (2.8, 0.14, quad_size * 0.88), make_transform(qx, 0.30, qz))

    print("3. Generating Road Network & Central Roundabout...")
    road_w = 16.0
    # East-West asphalt boulevard
    add_box("road_asphalt", (180.0, 0.10, road_w), make_transform(0, 0.05, 0))
    # North-South asphalt boulevard
    add_box("road_asphalt", (road_w, 0.10, 180.0), make_transform(0, 0.05, 0))
    # Central Roundabout asphalt circle
    add_cyl("road_asphalt", 23.0, 0.12, make_transform(0, 0.06, 0), sections=36)
    
    # Roundabout Central Island (Lawn & Water fountain)
    add_cyl("sidewalk_curb", 10.5, 0.50, make_transform(0, 0.30, 0), sections=32)
    add_cyl("park_lawn", 9.6, 0.12, make_transform(0, 0.58, 0), sections=32)
    add_cyl("fountain_water", 4.0, 0.20, make_transform(0, 0.70, 0), sections=24)
    add_sphere("road_yellow_line", 1.6, make_transform(0, 1.8, 0), subdivisions=2)

    # Road Markings: Double yellow central dividers
    for x_seg in [-56.0, 56.0]:
        add_box("road_yellow_line", (60.0, 0.04, 0.22), make_transform(x_seg, 0.11, -0.2))
        add_box("road_yellow_line", (60.0, 0.04, 0.22), make_transform(x_seg, 0.11, 0.2))
        # White lane divider dashes
        for z_lane in [-4.0, 4.0]:
            for x_dash in range(int(x_seg - 25), int(x_seg + 25), 6):
                add_box("road_white_line", (3.2, 0.04, 0.25), make_transform(x_dash, 0.11, z_lane))

    for z_seg in [-56.0, 56.0]:
        add_box("road_yellow_line", (0.22, 0.04, 60.0), make_transform(-0.2, 0.11, z_seg))
        add_box("road_yellow_line", (0.22, 0.04, 60.0), make_transform(0.2, 0.11, z_seg))
        for x_lane in [-4.0, 4.0]:
            for z_dash in range(int(z_seg - 25), int(z_seg + 25), 6):
                add_box("road_white_line", (0.25, 0.04, 3.2), make_transform(x_lane, 0.11, z_dash))

    # Zebra Crossings around roundabout
    for angle_deg in [0, 90, 180, 270]:
        rad = math.radians(angle_deg)
        dist = 27.0
        cx = dist * math.cos(rad)
        cz = dist * math.sin(rad)
        for i in range(-5, 6):
            if angle_deg in [0, 180]:
                add_box("road_white_line", (3.8, 0.04, 0.65), make_transform(cx, 0.11, cz + i * 1.25))
            else:
                add_box("road_white_line", (0.65, 0.04, 3.8), make_transform(cx + i * 1.25, 0.11, cz))

    print("4. Generating Multi-Colored Architectural Buildings...")
    def build_tower(cx, cz, w, d, floors, fl_h, facade_mat, glass_mat, has_solar=False):
        tot_h = floors * fl_h
        # 1. Main structure
        add_box(facade_mat, (w, tot_h, d), make_transform(cx, tot_h / 2.0, cz))
        # 2. Glass window bands per floor
        for f in range(floors):
            fy = (f + 0.5) * fl_h
            wh = fl_h * 0.48
            add_box(glass_mat, (w * 0.94, wh, d + 0.12), make_transform(cx, fy, cz))
            add_box(glass_mat, (w + 0.12, wh, d * 0.92), make_transform(cx, fy, cz))
        # 3. Roof parapet
        add_box("roof_penthouse", (w * 0.96, 0.7, d * 0.96), make_transform(cx, tot_h + 0.35, cz))
        # 4. Roof features (Solar panels or Penthouse)
        if has_solar:
            add_box("roof_solar_navy", (w * 0.75, 0.3, d * 0.75), make_transform(cx, tot_h + 0.8, cz))
        else:
            add_box("roof_penthouse", (w * 0.40, 2.2, d * 0.40), make_transform(cx, tot_h + 1.6, cz))

    # --- QUADRANT 1: NORTH-WEST (Modern Glass Towers - White & Sand) ---
    build_tower(-42.0, -42.0, 18.0, 18.0, floors=14, fl_h=3.2, facade_mat="facade_modern_white", glass_mat="glass_blue_tower", has_solar=True)
    build_tower(-65.0, -38.0, 14.0, 22.0, floors=8, fl_h=3.0, facade_mat="facade_warm_sand", glass_mat="glass_cyan_office")
    build_tower(-38.0, -66.0, 20.0, 14.0, floors=7, fl_h=3.0, facade_mat="facade_slate_gray", glass_mat="glass_blue_tower")
    build_tower(-66.0, -66.0, 12.0, 12.0, floors=5, fl_h=2.8, facade_mat="facade_terracotta", glass_mat="glass_cyan_office")

    # --- QUADRANT 2: NORTH-EAST (Warm Terracotta & Sand Residential Blocks) ---
    build_tower(42.0, -40.0, 16.0, 24.0, floors=10, fl_h=3.0, facade_mat="facade_warm_sand", glass_mat="glass_blue_tower", has_solar=True)
    build_tower(66.0, -42.0, 14.0, 16.0, floors=8, fl_h=3.0, facade_mat="facade_terracotta", glass_mat="glass_cyan_office")
    build_tower(44.0, -66.0, 22.0, 12.0, floors=7, fl_h=2.9, facade_mat="facade_modern_white", glass_mat="glass_blue_tower")
    build_tower(66.0, -66.0, 14.0, 14.0, floors=6, fl_h=2.8, facade_mat="facade_slate_gray", glass_mat="glass_cyan_office")

    # --- QUADRANT 3: SOUTH-WEST (High-Rise Skyscraper Complex) ---
    build_tower(-44.0, 42.0, 16.0, 18.0, floors=18, fl_h=3.2, facade_mat="facade_modern_white", glass_mat="glass_blue_tower", has_solar=False)
    build_tower(-66.0, 44.0, 14.0, 20.0, floors=10, fl_h=3.0, facade_mat="facade_warm_sand", glass_mat="glass_cyan_office")
    build_tower(-42.0, 68.0, 20.0, 12.0, floors=8, fl_h=3.0, facade_mat="facade_terracotta", glass_mat="glass_blue_tower")

    # --- QUADRANT 4: SOUTH-EAST (BBMP Ward 112 Command Hub & Tech Pavilion) ---
    build_tower(44.0, 44.0, 20.0, 20.0, floors=12, fl_h=3.1, facade_mat="facade_slate_gray", glass_mat="glass_cyan_office", has_solar=True)
    build_tower(68.0, 42.0, 12.0, 18.0, floors=8, fl_h=2.9, facade_mat="facade_modern_white", glass_mat="glass_blue_tower")
    build_tower(44.0, 68.0, 18.0, 14.0, floors=6, fl_h=2.8, facade_mat="facade_warm_sand", glass_mat="glass_cyan_office")

    print("5. Generating Street Trees with Lush Foliage...")
    def add_tree(tx, tz, h=4.4):
        foliage_mat = "tree_foliage_lush" if (tx + tz) % 2 == 0 else "tree_foliage_bright"
        add_cyl("tree_trunk", 0.22, h * 0.45, make_transform(tx, h * 0.22, tz), sections=8)
        add_sphere(foliage_mat, h * 0.38, make_transform(tx, h * 0.65, tz), subdivisions=2)
        add_sphere(foliage_mat, h * 0.28, make_transform(tx, h * 0.88, tz), subdivisions=2)

    tree_coords = [
        (-28, -10), (-36, -10), (-46, -10), (-56, -10), (-68, -10),
        (28, -10), (36, -10), (46, -10), (56, -10), (68, -10),
        (-28, 10), (-36, 10), (-46, 10), (-56, 10), (-68, 10),
        (28, 10), (36, 10), (46, 10), (56, 10), (68, 10),
        (-10, -28), (-10, -36), (-10, -46), (-10, -56), (-10, -68),
        (10, -28), (10, -36), (10, -46), (10, -56), (10, -68),
        (-10, 28), (-10, 36), (-10, 46), (-10, 56), (-10, 68),
        (10, 28), (10, 36), (10, 46), (10, 56), (10, 68),
    ]
    for tx, tz in tree_coords:
        add_tree(tx, tz)

    print("6. Generating 3D Civic GPS Pins (O, B, Pothole, Waste)...")
    def add_pin(pin_mat, px, py, pz, radius=2.4):
        # White stem
        add_cyl("pin_white_core", 0.28, 5.5, make_transform(px, py - 2.75, pz), sections=12)
        # Colored teardrop sphere
        add_sphere(pin_mat, radius, make_transform(px, py, pz), subdivisions=3)
        # White center core
        add_sphere("pin_white_core", radius * 0.52, make_transform(px, py, pz), subdivisions=2)

    # Pin 'O' (Electric Blue) over NW Tower A (48m altitude)
    add_pin("pin_electric_blue", -42.0, 49.0, -42.0)
    # Pin 'B' (Electric Blue) over SE BBMP Hub (42m altitude)
    add_pin("pin_electric_blue", 44.0, 43.0, 44.0)
    # Critical Alert Pin (Crimson Red) over Pothole #PT-104 (East Road)
    add_pin("pin_crimson_red", 46.0, 10.0, 4.0, radius=2.0)
    # Pothole physical road patch (dark recessed cylinder)
    add_cyl("road_asphalt", 1.8, 0.06, make_transform(46.0, 0.08, 4.0), sections=16)
    # Alert Pin (Emerald Green) over BBMP Solid Waste #GB-209 (North sidewalk)
    add_pin("pin_emerald_green", -48.0, 10.0, -10.0, radius=2.0)

    print("7. Generating Multi-Colored 3D Trajectory Ribbons...")
    def add_ribbon(mat_key, points, width=0.85):
        for i in range(len(points) - 1):
            p1 = np.array(points[i], dtype=float)
            p2 = np.array(points[i + 1], dtype=float)
            dir_vec = p2 - p1
            length = np.linalg.norm(dir_vec)
            if length < 1e-4:
                continue
            mid = (p1 + p2) / 2.0
            yaw = math.atan2(dir_vec[0], dir_vec[2])
            pitch = -math.atan2(dir_vec[1], math.sqrt(dir_vec[0]**2 + dir_vec[2]**2))
            tf = make_transform(mid[0], mid[1], mid[2], rx=pitch, ry=yaw)
            add_box(mat_key, (width, 0.22, length), tf)

    # 1. Cyan flow: West boulevard -> Roundabout -> South boulevard
    cyan_route = [
        (-80.0, 1.4, 4.0), (-40.0, 1.4, 4.0), (-25.0, 1.8, 6.5),
        (-15.0, 2.0, 16.0), (-6.0, 2.0, 25.0), (-4.0, 1.8, 42.0), (-4.0, 1.4, 80.0)
    ]
    add_ribbon("ribbon_cyan", cyan_route, width=0.85)

    # 2. Neon Green flow: North boulevard -> Roundabout -> East boulevard
    green_route = [
        (4.0, 1.4, -80.0), (4.0, 1.6, -42.0), (6.5, 1.8, -25.0),
        (16.0, 2.0, -15.0), (25.0, 2.0, -6.0), (42.0, 1.8, -4.0), (80.0, 1.4, -4.0)
    ]
    add_ribbon("ribbon_neon_green", green_route, width=0.85)

    # 3. Magenta / Pink flow: Diagonal transit corridor across city center
    pink_route = [
        (-60.0, 1.4, -4.0), (-30.0, 2.2, -4.0), (-12.0, 3.0, 0.0),
        (0.0, 3.4, 12.0), (16.0, 2.6, 28.0), (32.0, 1.8, 50.0), (50.0, 1.4, 75.0)
    ]
    add_ribbon("ribbon_magenta_pink", pink_route, width=0.75)

    # 4. Royal Blue telemetry arch connecting Pin O to Pin B
    blue_arch = [
        (-42.0, 48.0, -42.0), (-30.0, 36.0, -30.0), (-15.0, 24.0, -15.0),
        (0.0, 16.0, 0.0), (15.0, 24.0, 15.0), (30.0, 34.0, 30.0), (44.0, 42.0, 44.0)
    ]
    add_ribbon("ribbon_royal_blue", blue_arch, width=0.65)

    # 5. Amber Orange flow: South-West district loop
    amber_route = [
        (-65.0, 1.4, 25.0), (-45.0, 1.6, 25.0), (-30.0, 2.0, 15.0),
        (-18.0, 2.2, 0.0), (-25.0, 2.0, -18.0), (-45.0, 1.6, -25.0)
    ]
    add_ribbon("ribbon_amber_orange", amber_route, width=0.70)

    print("8. Exporting Combined Scene with Named PBR Nodes...")
    scene = trimesh.Scene()
    
    total_vertices = 0
    total_faces = 0
    
    for mat_key, mesh_list in buckets.items():
        if not mesh_list:
            continue
        merged = trimesh.util.concatenate(mesh_list)
        pbr_mat = materials[mat_key]
        merged.visual.material = pbr_mat
        
        node_name = mat_key.upper()
        if node_name == "ROAD_ASPHALT":
            node_name = "MAIN_ROAD_ASPHALT"
            
        scene.add_geometry(merged, node_name=node_name)
        total_vertices += len(merged.vertices)
        total_faces += len(merged.faces)

    print(f"Total Named Geometries in Scene: {len(scene.geometry)}")
    print(f"Total Vertices: {total_vertices:,}")
    print(f"Total Faces: {total_faces:,}")
    print(f"Scene Bounds:\n{scene.bounds}")
    print(f"Scene Extents: {scene.extents}")

    output_glb = os.path.abspath("app/src/main/assets/option_a_25d_twin.glb")
    scene.export(output_glb, include_normals=True)
    print(f"SUCCESS: Exported {output_glb} ({os.path.getsize(output_glb) / 1024 / 1024:.2f} MB)")

if __name__ == "__main__":
    generate_option_a_twin()
