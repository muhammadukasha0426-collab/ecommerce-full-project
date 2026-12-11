import { Component, Suspense, useRef, useState, type ReactNode } from 'react';
import { Canvas } from '@react-three/fiber';
import { Environment, OrbitControls, useGLTF, Html, useProgress } from '@react-three/drei';
import { Maximize2, Minimize2, RotateCcw, RefreshCw, Box } from 'lucide-react';
import type { OrbitControls as OrbitControlsImpl } from 'three-stdlib';

interface ViewerErrorBoundaryProps {
  fallback: ReactNode;
  children: ReactNode;
}

interface ViewerErrorBoundaryState {
  hasError: boolean;
}

class ViewerErrorBoundary extends Component<ViewerErrorBoundaryProps, ViewerErrorBoundaryState> {
  state: ViewerErrorBoundaryState = { hasError: false };

  static getDerivedStateFromError(): ViewerErrorBoundaryState {
    return { hasError: true };
  }

  render() {
    if (this.state.hasError) {
      return this.props.fallback;
    }
    return this.props.children;
  }
}

function LoadingIndicator() {
  const { progress } = useProgress();
  return (
    <Html center>
      <div className="rounded-lg bg-white/90 px-4 py-2 text-center shadow-md backdrop-blur">
        <p className="text-xs font-medium text-[var(--text-ink)]">Loading 3D Garment</p>
        <p className="mt-0.5 font-mono text-[11px] text-[var(--emerald)]">{Math.round(progress)}%</p>
      </div>
    </Html>
  );
}

function ModelLoader({ url, scale = 1 }: { url: string; scale?: number }) {
  const { scene } = useGLTF(url);
  return <primitive object={scene} scale={scale} position={[0, -0.8, 0]} />;
}

export interface Product3DViewerProps {
  glbUrl: string | null | undefined;
  scale?: number;
  productName: string;
  fallback2D: ReactNode;
}

export function Product3DViewer({ glbUrl, scale = 1, productName, fallback2D }: Product3DViewerProps) {
  const [autoRotate, setAutoRotate] = useState(true);
  const [fullscreen, setFullscreen] = useState(false);
  const controlsRef = useRef<OrbitControlsImpl | null>(null);
  const containerRef = useRef<HTMLDivElement | null>(null);

  if (!glbUrl) {
    return <>{fallback2D}</>;
  }

  const toggleFullscreen = async () => {
    if (!containerRef.current) return;
    if (!document.fullscreenElement) {
      await containerRef.current.requestFullscreen?.();
      setFullscreen(true);
    } else {
      await document.exitFullscreen?.();
      setFullscreen(false);
    }
  };

  const resetCamera = () => {
    controlsRef.current?.reset();
  };

  return (
    <ViewerErrorBoundary fallback={fallback2D}>
      <div
        ref={containerRef}
        className="relative h-[420px] w-full overflow-hidden rounded-2xl border border-[var(--border-soft)] bg-[var(--bg-sand)] sm:h-[540px]"
        aria-label={`Interactive 3D view of ${productName}`}
      >
        <Canvas camera={{ position: [0, 1.1, 2.8], fov: 42 }} dpr={[1, 2]}>
          <ambientLight intensity={0.7} />
          <directionalLight position={[4, 6, 4]} intensity={1.1} />
          <Suspense fallback={<LoadingIndicator />}>
            <ModelLoader url={glbUrl} scale={scale} />
            <Environment preset="studio" />
          </Suspense>
          <OrbitControls
            ref={controlsRef}
            enablePan={false}
            enableZoom
            autoRotate={autoRotate}
            autoRotateSpeed={1.2}
            minDistance={1.5}
            maxDistance={5}
          />
        </Canvas>

        {/* Top badge */}
        <div className="pointer-events-none absolute left-4 top-4 inline-flex items-center gap-1.5 rounded-full bg-white/85 px-3 py-1 text-[11px] font-medium text-[var(--text-ink)] backdrop-blur">
          <Box className="h-3.5 w-3.5 text-[var(--emerald)]" />
          360° Interactive 3D
        </div>

        {/* Controls */}
        <div className="absolute bottom-4 right-4 flex items-center gap-2">
          <button
            type="button"
            onClick={() => setAutoRotate((r) => !r)}
            aria-label="Toggle auto-rotation"
            className={`inline-flex items-center gap-1.5 rounded-full px-3 py-1.5 text-xs font-medium shadow-sm backdrop-blur cursor-pointer ${
              autoRotate ? 'bg-[var(--emerald)] text-white' : 'bg-white/90 text-[var(--text-ink)]'
            }`}
          >
            <RefreshCw className="h-3.5 w-3.5" />
            Auto
          </button>
          <button
            type="button"
            onClick={resetCamera}
            aria-label="Reset camera view"
            className="rounded-full bg-white/90 p-2 text-[var(--text-ink)] shadow-sm backdrop-blur hover:bg-white cursor-pointer"
          >
            <RotateCcw className="h-3.5 w-3.5" />
          </button>
          <button
            type="button"
            onClick={toggleFullscreen}
            aria-label={fullscreen ? 'Exit fullscreen' : 'Enter fullscreen'}
            className="rounded-full bg-white/90 p-2 text-[var(--text-ink)] shadow-sm backdrop-blur hover:bg-white cursor-pointer"
          >
            {fullscreen ? <Minimize2 className="h-3.5 w-3.5" /> : <Maximize2 className="h-3.5 w-3.5" />}
          </button>
        </div>
      </div>
    </ViewerErrorBoundary>
  );
}
