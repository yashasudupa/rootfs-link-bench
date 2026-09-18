import bpy
import os
import threading
import time
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import urlparse, parse_qs

# ============================================================
# UrbanSetu - South Building 3D Streaming
# ============================================================

HOST = "0.0.0.0"
PORT = 8000

GLB_PATH = r"C:\Users\Shankar\UrbanSetu\app\src\main\assets\SouthBuilding_Reconstruction.glb"

latest_frame = None
frame_lock = threading.Lock()
camera_command = "none"


# ============================================================
# Load South Building
# ============================================================

def load_south_building():

    # Remove default cube/camera/light/etc.
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)

    # Remove old collections if necessary
    for datablocks in (
        bpy.data.meshes,
        bpy.data.curves,
        bpy.data.materials,
    ):
        pass

    if not os.path.exists(GLB_PATH):
        print("ERROR: South Building GLB not found:")
        print(GLB_PATH)
        return

    print("Loading South Building GLB...")
    print(GLB_PATH)

    try:
        bpy.ops.import_scene.gltf(
            filepath=GLB_PATH
        )

        print("South Building GLB loaded successfully.")

    except Exception as e:
        print("ERROR loading GLB:")
        print(e)


# ============================================================
# Find/Create Camera
# ============================================================

def setup_camera():

    camera = bpy.context.scene.camera

    if camera is not None:
        print("Using existing camera.")
        return camera

    print("No camera found. Creating camera.")

    camera_data = bpy.data.cameras.new(
        "UrbanSetu_Camera"
    )

    camera = bpy.data.objects.new(
        "UrbanSetu_Camera",
        camera_data
    )

    bpy.context.collection.objects.link(camera)

    camera.location = (0, -10, 5)

    camera.rotation_euler = (
        1.3,
        0,
        0
    )

    camera.data.lens = 50

    bpy.context.scene.camera = camera

    return camera


# ============================================================
# Camera Controls
# ============================================================

def apply_camera_command(command):

    camera = bpy.context.scene.camera

    if camera is None:
        print("ERROR: No active camera.")
        return

    if command == "left":
        camera.rotation_euler[2] += 0.08

    elif command == "right":
        camera.rotation_euler[2] -= 0.08

    elif command == "up":
        camera.rotation_euler[0] += 0.05

    elif command == "down":
        camera.rotation_euler[0] -= 0.05

    elif command == "zoom_in":
        camera.data.lens += 5

    elif command == "zoom_out":
        camera.data.lens = max(
            20,
            camera.data.lens - 5
        )

    print("Camera command:", command)


# ============================================================
# Render Frame
# ============================================================

def render_frame():

    global latest_frame

    scene = bpy.context.scene

    old_x = scene.render.resolution_x
    old_y = scene.render.resolution_y
    old_percentage = scene.render.resolution_percentage
    old_format = scene.render.image_settings.file_format
    old_path = scene.render.filepath

    scene.render.resolution_x = 640
    scene.render.resolution_y = 360
    scene.render.resolution_percentage = 100

    scene.render.image_settings.file_format = "JPEG"

    scene.render.filepath = (
        bpy.app.tempdir +
        "urbansetu_frame.jpg"
    )

    try:

        bpy.ops.render.render(
            write_still=True
        )

        with open(
            scene.render.filepath,
            "rb"
        ) as f:

            image_data = f.read()

        with frame_lock:
            latest_frame = image_data

        print("UrbanSetu frame rendered")

    except Exception as e:

        print("Render error:", e)

    finally:

        scene.render.resolution_x = old_x
        scene.render.resolution_y = old_y
        scene.render.resolution_percentage = old_percentage
        scene.render.image_settings.file_format = old_format
        scene.render.filepath = old_path


# ============================================================
# HTTP Server
# ============================================================

class StreamHandler(BaseHTTPRequestHandler):

    def log_message(self, format, *args):
        pass

    def do_GET(self):

        global camera_command

        # ----------------------------------------------------
        # Camera Control
        # ----------------------------------------------------

        if self.path.startswith("/control"):

            query = urlparse(
                self.path
            ).query

            params = parse_qs(query)

            command = params.get(
                "cmd",
                ["none"]
            )[0]

            valid_commands = [
                "left",
                "right",
                "up",
                "down",
                "zoom_in",
                "zoom_out"
            ]

            if command in valid_commands:

                camera_command = command

                print(
                    "Received command:",
                    command
                )

                response = (
                    "Command received: "
                    + command
                )

            else:

                response = "Invalid command"

            self.send_response(200)

            self.send_header(
                "Content-Type",
                "text/plain"
            )

            self.send_header(
                "Access-Control-Allow-Origin",
                "*"
            )

            self.end_headers()

            self.wfile.write(
                response.encode()
            )

            return

        # ----------------------------------------------------
        # Web Page
        # ----------------------------------------------------

        if self.path == "/":

            html = """
<!DOCTYPE html>

<html>

<head>

<title>UrbanSetu 3D Digital Twin</title>

<meta name="viewport"
content="width=device-width, initial-scale=1.0">

</head>

<body style="
margin:0;
background:#202020;
color:white;
font-family:Arial;
text-align:center;
">

<h2>UrbanSetu 3D Digital Twin</h2>

<img
src="/stream"
width="640"
style="max-width:100%;height:auto;"
>

<br><br>

<button onclick="fetch('/control?cmd=left')">
LEFT
</button>

<button onclick="fetch('/control?cmd=right')">
RIGHT
</button>

<button onclick="fetch('/control?cmd=up')">
UP
</button>

<button onclick="fetch('/control?cmd=down')">
DOWN
</button>

<button onclick="fetch('/control?cmd=zoom_in')">
ZOOM +
</button>

<button onclick="fetch('/control?cmd=zoom_out')">
ZOOM -
</button>

</body>

</html>
"""

            self.send_response(200)

            self.send_header(
                "Content-Type",
                "text/html"
            )

            self.send_header(
                "Cache-Control",
                "no-cache"
            )

            self.end_headers()

            self.wfile.write(
                html.encode()
            )

            return

        # ----------------------------------------------------
        # Stream
        # ----------------------------------------------------

        if self.path == "/stream":

            self.send_response(200)

            self.send_header(
                "Content-Type",
                "multipart/x-mixed-replace; boundary=frame"
            )

            self.send_header(
                "Cache-Control",
                "no-cache"
            )

            self.send_header(
                "Pragma",
                "no-cache"
            )

            self.end_headers()

            try:

                while True:

                    with frame_lock:
                        frame = latest_frame

                    if frame:

                        self.wfile.write(
                            b"--frame\r\n"
                            b"Content-Type: image/jpeg\r\n"
                            b"Content-Length: "
                            + str(len(frame)).encode()
                            + b"\r\n\r\n"
                            + frame
                            + b"\r\n"
                        )

                        self.wfile.flush()

                    time.sleep(0.5)

            except (
                BrokenPipeError,
                ConnectionResetError
            ):

                pass

            return

        self.send_response(404)
        self.end_headers()


# ============================================================
# Start Server
# ============================================================

def start_server():

    server = ThreadingHTTPServer(
        (HOST, PORT),
        StreamHandler
    )

    thread = threading.Thread(
        target=server.serve_forever,
        daemon=True
    )

    thread.start()

    print("")
    print("======================================")
    print(" UrbanSetu 3D Streaming Server")
    print(" South Building Reconstruction")
    print("======================================")

    print("")
    print("Laptop:")
    print("http://127.0.0.1:8000")

    print("")
    print("Android Emulator:")
    print("http://10.0.2.2:8000")

    print("")
    print("Stream:")
    print("http://10.0.2.2:8000/stream")

    print("")
    print("======================================")


# ============================================================
# Update Stream
# ============================================================

def update_stream():

    global camera_command

    if camera_command != "none":

        apply_camera_command(
            camera_command
        )

        camera_command = "none"

    render_frame()

    return 2.0


# ============================================================
# MAIN
# ============================================================

print("")
print("Starting UrbanSetu South Building...")
print("")

load_south_building()

setup_camera()

start_server()

bpy.app.timers.register(
    update_stream,
    first_interval=1.0
)

print("")
print("UrbanSetu stream is running.")
print("Waiting for camera commands...")
print("")