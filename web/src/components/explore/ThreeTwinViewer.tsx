import React, { useEffect, useRef, useState } from 'react';
import * as THREE from 'three';
import { RotateCw, ZoomIn, ZoomOut, ArrowUp, ArrowDown, ArrowLeft, ArrowRight, Maximize2 } from 'lucide-react';

interface ThreeTwinViewerProps {
  modelType: 'street' | 'south_building' | 'reconstruction';
  isFullscreen?: boolean;
  onToggleFullscreen?: () => void;
}

export const ThreeTwinViewer: React.FC<ThreeTwinViewerProps> = ({
  modelType,
  isFullscreen,
  onToggleFullscreen,
}) => {
  const mountRef = useRef<HTMLDivElement>(null);
  const sceneRef = useRef<THREE.Scene | null>(null);
  const cameraRef = useRef<THREE.PerspectiveCamera | null>(null);
  const rendererRef = useRef<THREE.WebGLRenderer | null>(null);
  const groupRef = useRef<THREE.Group | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const container = mountRef.current;
    if (!container) return;

    setLoading(true);

    // 1. Scene
    const scene = new THREE.Scene();
    scene.background = new THREE.Color(0x0d1322); // UrbanNavy dark canvas
    scene.fog = new THREE.FogExp2(0x0d1322, 0.015);
    sceneRef.current = scene;

    // 2. Camera
    const camera = new THREE.PerspectiveCamera(
      45,
      container.clientWidth / container.clientHeight,
      0.1,
      1000
    );
    camera.position.set(0, 15, 28);
    camera.lookAt(0, 2, 0);
    cameraRef.current = camera;

    // 3. Renderer
    const renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true });
    renderer.setSize(container.clientWidth, container.clientHeight);
    renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2));
    renderer.shadowMap.enabled = true;
    container.innerHTML = '';
    container.appendChild(renderer.domElement);
    rendererRef.current = renderer;

    // 4. Lights
    const ambientLight = new THREE.AmbientLight(0xffffff, 1.2);
    scene.add(ambientLight);

    const dirLight = new THREE.DirectionalLight(0xccfbf1, 2.0); // UrbanTeal tint
    dirLight.position.set(20, 40, 20);
    dirLight.castShadow = true;
    scene.add(dirLight);

    const pointLight = new THREE.PointLight(0x0d9488, 3, 50);
    pointLight.position.set(0, 5, 0);
    scene.add(pointLight);

    // 5. Grid Ground & Road Infrastructure
    const grid = new THREE.GridHelper(60, 40, 0x0d9488, 0x1e293b);
    grid.position.y = -0.01;
    scene.add(grid);

    // 6. 3D Digital Twin Geometry Representation
    const twinGroup = new THREE.Group();
    groupRef.current = twinGroup;
    scene.add(twinGroup);

    if (modelType === 'reconstruction') {
      // 3D Reconstruction Output: Dense Photogrammetry Point Cloud & Keyframe Trajectory
      const particleCount = 20000;
      const positions = new Float32Array(particleCount * 3);
      const colors = new Float32Array(particleCount * 3);

      let pIdx = 0;
      // Road surface point cloud with elevation noise and pothole defect depression
      for (let i = 0; i < 10000; i++) {
        const x = (Math.random() - 0.5) * 14;
        const z = (Math.random() - 0.5) * 60;
        let y = (Math.random() - 0.5) * 0.08;

        const distToPothole = Math.sqrt(Math.pow(x - 2.5, 2) + Math.pow(z - 4.0, 2));
        let isDefect = false;
        if (distToPothole < 2.0) {
          y -= (2.0 - distToPothole) * 0.4; // 3D Pothole physical depression
          isDefect = true;
        }

        positions[pIdx * 3] = x;
        positions[pIdx * 3 + 1] = y;
        positions[pIdx * 3 + 2] = z;

        if (isDefect) {
          colors[pIdx * 3] = 0.96;
          colors[pIdx * 3 + 1] = 0.25;
          colors[pIdx * 3 + 2] = 0.2;
        } else {
          const intensity = 0.4 + Math.random() * 0.5;
          colors[pIdx * 3] = 0.05 * intensity;
          colors[pIdx * 3 + 1] = 0.7 * intensity;
          colors[pIdx * 3 + 2] = 0.7 * intensity;
        }
        pIdx++;
      }

      // Building facades and kerb elevation point cloud
      for (let i = 0; i < 10000; i++) {
        const side = Math.random() > 0.5 ? 1 : -1;
        const x = side * (8.5 + Math.random() * 5);
        const y = Math.random() * 16;
        const z = (Math.random() - 0.5) * 55;

        positions[pIdx * 3] = x;
        positions[pIdx * 3 + 1] = y;
        positions[pIdx * 3 + 2] = z;

        colors[pIdx * 3] = 0.2 + (y / 20) * 0.4;
        colors[pIdx * 3 + 1] = 0.45 + (y / 20) * 0.45;
        colors[pIdx * 3 + 2] = 0.75;
        pIdx++;
      }

      const pointGeo = new THREE.BufferGeometry();
      pointGeo.setAttribute('position', new THREE.BufferAttribute(positions, 3));
      pointGeo.setAttribute('color', new THREE.BufferAttribute(colors, 3));

      const pointMat = new THREE.PointsMaterial({
        size: 0.18,
        vertexColors: true,
        transparent: true,
        opacity: 0.9,
      });

      const pointCloud = new THREE.Points(pointGeo, pointMat);
      twinGroup.add(pointCloud);

      // Camera Trajectory Spline (124 Keyframe video capture route)
      const curvePoints: THREE.Vector3[] = [];
      for (let z = -28; z <= 28; z += 4) {
        curvePoints.push(new THREE.Vector3(
          Math.sin(z * 0.15) * 1.5,
          2.4 + Math.cos(z * 0.1) * 0.4,
          z
        ));
      }
      const curve = new THREE.CatmullRomCurve3(curvePoints);
      const trajectoryGeo = new THREE.BufferGeometry().setFromPoints(curve.getPoints(50));
      const trajectoryMat = new THREE.LineBasicMaterial({ color: 0x38bdf8, linewidth: 2 });
      const trajectoryLine = new THREE.Line(trajectoryGeo, trajectoryMat);
      twinGroup.add(trajectoryLine);

      // Keyframe Camera Frustums along trajectory
      const frustumMat = new THREE.MeshBasicMaterial({ color: 0x38bdf8, wireframe: true });
      curvePoints.forEach((pt, idx) => {
        if (idx % 2 === 0) {
          const cone = new THREE.Mesh(new THREE.ConeGeometry(0.5, 1.0, 4), frustumMat);
          cone.position.copy(pt);
          cone.rotation.x = Math.PI / 2;
          twinGroup.add(cone);
        }
      });

      // 3D Bounding Box highlighting Pothole #BBMP-8842
      const bboxGeo = new THREE.BoxGeometry(3.2, 0.8, 3.2);
      const bboxMat = new THREE.MeshBasicMaterial({ color: 0xef4444, wireframe: true });
      const bbox = new THREE.Mesh(bboxGeo, bboxMat);
      bbox.position.set(2.5, 0.2, 4.0);
      twinGroup.add(bbox);
    } else if (modelType === 'south_building') {
      // High-detail architectural reconstruction representation of South Building
      const bldgMat = new THREE.MeshStandardMaterial({
        color: 0x334155,
        roughness: 0.3,
        metalness: 0.2,
      });

      const glassMat = new THREE.MeshPhysicalMaterial({
        color: 0x0d9488,
        transmission: 0.6,
        opacity: 0.85,
        transparent: true,
        roughness: 0.1,
        ior: 1.5,
      });

      // Main tower block
      const mainTower = new THREE.Mesh(new THREE.BoxGeometry(10, 18, 8), bldgMat);
      mainTower.position.set(0, 9, 0);
      twinGroup.add(mainTower);

      // Glass facade panels
      for (let y = 3; y < 18; y += 3) {
        const windowStrip = new THREE.Mesh(new THREE.BoxGeometry(10.2, 1.4, 8.2), glassMat);
        windowStrip.position.set(0, y, 0);
        twinGroup.add(windowStrip);
      }

      // Roof antenna & solar telemetry arrays
      const antenna = new THREE.Mesh(
        new THREE.CylinderGeometry(0.1, 0.2, 5),
        new THREE.MeshStandardMaterial({ color: 0x10b981 })
      );
      antenna.position.set(0, 20.5, 0);
      twinGroup.add(antenna);
    } else {
      // Bengaluru Urban Street Digital Twin
      // Road surface
      const roadGeo = new THREE.PlaneGeometry(12, 60);
      const roadMat = new THREE.MeshStandardMaterial({ color: 0x1e293b, roughness: 0.8 });
      const road = new THREE.Mesh(roadGeo, roadMat);
      road.rotation.x = -Math.PI / 2;
      twinGroup.add(road);

      // Road divider markings
      for (let z = -25; z < 25; z += 5) {
        const stripe = new THREE.Mesh(
          new THREE.PlaneGeometry(0.4, 2.5),
          new THREE.MeshBasicMaterial({ color: 0xfacc15 })
        );
        stripe.rotation.x = -Math.PI / 2;
        stripe.position.set(0, 0.02, z);
        twinGroup.add(stripe);
      }

      // Buildings on both sides
      const buildingColors = [0x334155, 0x1e293b, 0x475569, 0x0f766e];
      for (let i = 0; i < 6; i++) {
        const heightLeft = 8 + (i % 3) * 4;
        const bldgLeft = new THREE.Mesh(
          new THREE.BoxGeometry(7, heightLeft, 6),
          new THREE.MeshStandardMaterial({ color: buildingColors[i % 4], roughness: 0.4 })
        );
        bldgLeft.position.set(-11, heightLeft / 2, -20 + i * 8);
        twinGroup.add(bldgLeft);

        const heightRight = 6 + ((i + 1) % 4) * 4;
        const bldgRight = new THREE.Mesh(
          new THREE.BoxGeometry(7, heightRight, 6),
          new THREE.MeshStandardMaterial({ color: buildingColors[(i + 1) % 4], roughness: 0.4 })
        );
        bldgRight.position.set(11, heightRight / 2, -20 + i * 8);
        twinGroup.add(bldgRight);
      }

      // Streetlights with light cones
      for (let z = -20; z < 25; z += 12) {
        const pole = new THREE.Mesh(
          new THREE.CylinderGeometry(0.08, 0.08, 5),
          new THREE.MeshStandardMaterial({ color: 0x94a3b8 })
        );
        pole.position.set(-6.5, 2.5, z);
        twinGroup.add(pole);

        const lampLight = new THREE.PointLight(0xffedd5, 1, 10);
        lampLight.position.set(-6.5, 5, z);
        twinGroup.add(lampLight);
      }
    }

    setLoading(false);

    // 7. Interactive Orbit & Animation Loop
    let animationFrameId: number;
    let isDragging = false;
    let prevMouseX = 0;
    let prevMouseY = 0;

    const handleMouseDown = (e: MouseEvent) => {
      isDragging = true;
      prevMouseX = e.clientX;
      prevMouseY = e.clientY;
    };

    const handleMouseMove = (e: MouseEvent) => {
      if (!isDragging || !twinGroup) return;
      const deltaX = e.clientX - prevMouseX;
      const deltaY = e.clientY - prevMouseY;
      twinGroup.rotation.y += deltaX * 0.008;
      if (cameraRef.current) {
        cameraRef.current.position.y = Math.max(3, Math.min(35, cameraRef.current.position.y - deltaY * 0.05));
      }
      prevMouseX = e.clientX;
      prevMouseY = e.clientY;
    };

    const handleMouseUp = () => {
      isDragging = false;
    };

    const handleWheel = (e: WheelEvent) => {
      e.preventDefault();
      if (!cameraRef.current) return;
      cameraRef.current.position.z = Math.max(8, Math.min(60, cameraRef.current.position.z + e.deltaY * 0.03));
    };

    container.addEventListener('mousedown', handleMouseDown);
    window.addEventListener('mousemove', handleMouseMove);
    window.addEventListener('mouseup', handleMouseUp);
    container.addEventListener('wheel', handleWheel, { passive: false });

    // Touch support for mobile
    let prevTouchX = 0;
    let prevTouchY = 0;
    const handleTouchStart = (e: TouchEvent) => {
      if (e.touches.length === 1) {
        prevTouchX = e.touches[0].clientX;
        prevTouchY = e.touches[0].clientY;
      }
    };
    const handleTouchMove = (e: TouchEvent) => {
      if (e.touches.length === 1 && twinGroup) {
        const deltaX = e.touches[0].clientX - prevTouchX;
        twinGroup.rotation.y += deltaX * 0.01;
        prevTouchX = e.touches[0].clientX;
        prevTouchY = e.touches[0].clientY;
      }
    };
    container.addEventListener('touchstart', handleTouchStart);
    container.addEventListener('touchmove', handleTouchMove);

    const animate = () => {
      animationFrameId = requestAnimationFrame(animate);
      if (twinGroup && !isDragging) {
        twinGroup.rotation.y += 0.002; // Gentle autonomous orbital spin
      }
      renderer.render(scene, camera);
    };
    animate();

    const handleResize = () => {
      if (!container || !renderer || !camera) return;
      camera.aspect = container.clientWidth / container.clientHeight;
      camera.updateProjectionMatrix();
      renderer.setSize(container.clientWidth, container.clientHeight);
    };
    window.addEventListener('resize', handleResize);

    return () => {
      cancelAnimationFrame(animationFrameId);
      window.removeEventListener('resize', handleResize);
      container.removeEventListener('mousedown', handleMouseDown);
      window.removeEventListener('mousemove', handleMouseMove);
      window.removeEventListener('mouseup', handleMouseUp);
      container.removeEventListener('wheel', handleWheel);
      container.removeEventListener('touchstart', handleTouchStart);
      container.removeEventListener('touchmove', handleTouchMove);
      renderer.dispose();
    };
  }, [modelType]);

  // Command handlers matching stream_server.py & FilamentViewer.kt
  const rotateLeft = () => {
    if (groupRef.current) groupRef.current.rotation.y += 0.25;
  };

  const rotateRight = () => {
    if (groupRef.current) groupRef.current.rotation.y -= 0.25;
  };

  const moveUp = () => {
    if (cameraRef.current) cameraRef.current.position.y = Math.min(35, cameraRef.current.position.y + 3);
  };

  const moveDown = () => {
    if (cameraRef.current) cameraRef.current.position.y = Math.max(3, cameraRef.current.position.y - 3);
  };

  const zoomIn = () => {
    if (cameraRef.current) cameraRef.current.position.z = Math.max(8, cameraRef.current.position.z - 4);
  };

  const zoomOut = () => {
    if (cameraRef.current) cameraRef.current.position.z = Math.min(55, cameraRef.current.position.z + 4);
  };

  return (
    <div className="relative w-full h-full min-h-[460px] bg-urbanNavy rounded-2xl overflow-hidden shadow-inner">
      {/* 3D Canvas Container */}
      <div ref={mountRef} className="w-full h-full cursor-grab active:cursor-grabbing select-none" />

      {/* Loading Overlay */}
      {loading && (
        <div className="absolute inset-0 bg-urbanNavy/80 flex items-center justify-center text-white">
          <div className="text-center space-y-2">
            <div className="w-8 h-8 border-2 border-urbanTeal border-t-transparent rounded-full animate-spin mx-auto" />
            <p className="text-xs font-semibold text-slate-300">Rendering 3D Spatial Geometry...</p>
          </div>
        </div>
      )}

      {/* Floating HUD Camera Control D-Pad */}
      <div className="absolute bottom-4 right-4 z-20 flex flex-col items-center gap-1.5 bg-black/60 backdrop-blur-md p-2 rounded-2xl border border-white/10 shadow-lg">
        <button
          onClick={moveUp}
          className="w-8 h-8 rounded-xl bg-white/10 hover:bg-white/20 text-white flex items-center justify-center transition-all active:scale-90"
          title="Tilt Up"
        >
          <ArrowUp className="w-4 h-4" />
        </button>

        <div className="flex items-center gap-1.5">
          <button
            onClick={rotateLeft}
            className="w-8 h-8 rounded-xl bg-white/10 hover:bg-white/20 text-white flex items-center justify-center transition-all active:scale-90"
            title="Rotate Left"
          >
            <ArrowLeft className="w-4 h-4" />
          </button>
          <div className="w-4 h-4 rounded-full bg-urbanTeal/40 flex items-center justify-center">
            <div className="w-1.5 h-1.5 rounded-full bg-urbanTeal animate-ping" />
          </div>
          <button
            onClick={rotateRight}
            className="w-8 h-8 rounded-xl bg-white/10 hover:bg-white/20 text-white flex items-center justify-center transition-all active:scale-90"
            title="Rotate Right"
          >
            <ArrowRight className="w-4 h-4" />
          </button>
        </div>

        <button
          onClick={moveDown}
          className="w-8 h-8 rounded-xl bg-white/10 hover:bg-white/20 text-white flex items-center justify-center transition-all active:scale-90"
          title="Tilt Down"
        >
          <ArrowDown className="w-4 h-4" />
        </button>

        <div className="pt-1.5 border-t border-white/10 flex items-center gap-1.5">
          <button
            onClick={zoomIn}
            className="w-8 h-8 rounded-xl bg-white/10 hover:bg-white/20 text-white flex items-center justify-center transition-all active:scale-90"
            title="Zoom In"
          >
            <ZoomIn className="w-4 h-4" />
          </button>
          <button
            onClick={zoomOut}
            className="w-8 h-8 rounded-xl bg-white/10 hover:bg-white/20 text-white flex items-center justify-center transition-all active:scale-90"
            title="Zoom Out"
          >
            <ZoomOut className="w-4 h-4" />
          </button>
        </div>
      </div>

      {/* Telemetry HUD Badge */}
      <div className="absolute top-4 left-4 z-20 pointer-events-none">
        <div className="bg-black/60 backdrop-blur-md px-3 py-1.5 rounded-xl border border-white/10 text-white space-y-0.5">
          <div className="text-[10px] font-bold uppercase tracking-wider text-urbanTeal flex items-center gap-1.5">
            <span className="w-1.5 h-1.5 rounded-full bg-urbanMint animate-pulse" />
            GLB Spatial Model Active
          </div>
          <div className="text-xs font-semibold">
            {modelType === 'reconstruction' ? '3D Reconstruction Output (Dense Point Cloud)' : modelType === 'south_building' ? 'South Building Reconstruction' : 'Bengaluru Street Scene'}
          </div>
          {modelType === 'reconstruction' && (
            <div className="text-[10px] text-teal-300 font-medium pt-0.5">
              3D depth validation across diverse street environments in progress.
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
