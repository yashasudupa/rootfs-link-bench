import React, { useEffect } from 'react';
import {
  CheckCircle2,
  Clock,
  AlertTriangle,
  Info,
  Video,
  X,
  UploadCloud,
  RotateCw
} from 'lucide-react';

export type ToastVariant = 'success' | 'info' | 'warning' | 'record' | 'save' | 'restart' | 'error';

export interface CivicToastProps {
  title?: string;
  message: string;
  variant?: ToastVariant;
  duration?: number;
  onClose: () => void;
}

export const CivicFloatingToast: React.FC<CivicToastProps> = ({
  title,
  message,
  variant = 'info',
  duration = 4500,
  onClose,
}) => {
  useEffect(() => {
    if (!duration || duration <= 0) return;
    const timer = setTimeout(() => {
      onClose();
    }, duration);
    return () => clearTimeout(timer);
  }, [duration, onClose]);

  const getIcon = () => {
    switch (variant) {
      case 'success':
        return <CheckCircle2 className="w-4 h-4 text-emerald-400 shrink-0" />;
      case 'warning':
        return <Clock className="w-4 h-4 text-amber-400 shrink-0" />;
      case 'error':
        return <AlertTriangle className="w-4 h-4 text-rose-400 shrink-0" />;
      case 'record':
        return <Video className="w-4 h-4 text-rose-400 animate-pulse shrink-0" />;
      case 'save':
        return <UploadCloud className="w-4 h-4 text-sky-400 shrink-0" />;
      case 'restart':
        return <RotateCw className="w-4 h-4 text-amber-400 shrink-0" />;
      case 'info':
      default:
        return <Info className="w-4 h-4 text-slate-300 shrink-0" />;
    }
  };

  const getBadgeColor = () => {
    switch (variant) {
      case 'success':
        return 'bg-emerald-500/20 border-emerald-500/30 text-emerald-300';
      case 'warning':
        return 'bg-amber-500/20 border-amber-500/30 text-amber-300';
      case 'error':
        return 'bg-rose-500/20 border-rose-500/30 text-rose-300';
      case 'record':
        return 'bg-rose-500/25 border-rose-500/40 text-rose-300';
      case 'save':
        return 'bg-sky-500/20 border-sky-500/30 text-sky-300';
      case 'restart':
        return 'bg-amber-500/20 border-amber-500/30 text-amber-300';
      case 'info':
      default:
        return 'bg-slate-800 border-slate-700 text-slate-300';
    }
  };

  return (
    <aside
      role="status"
      aria-live="polite"
      className="fixed top-3 left-1/2 -translate-x-1/2 z-[100] w-[92%] max-w-[360px] pointer-events-auto select-none transition-all duration-300 animate-in fade-in slide-in-from-top-2"
    >
      <div className="relative rounded-2xl bg-slate-900/95 backdrop-blur-md border border-slate-700/80 p-2.5 px-3.5 shadow-2xl shadow-black/80 flex items-center gap-3 text-white">
        <div className={`w-8 h-8 rounded-xl flex items-center justify-center shrink-0 border ${getBadgeColor()}`}>
          {getIcon()}
        </div>

        <div className="min-w-0 flex-1">
          {title && (
            <div className="text-[10px] font-mono font-bold uppercase tracking-wider text-slate-400 leading-tight truncate">
              {title}
            </div>
          )}
          <p className="text-xs font-semibold text-slate-100 leading-snug mt-0.5">
            {message}
          </p>
        </div>

        <button
          onClick={onClose}
          className="w-6 h-6 rounded-lg hover:bg-white/10 flex items-center justify-center text-slate-400 hover:text-white transition-colors shrink-0 cursor-pointer"
          aria-label="Dismiss notification"
          title="Dismiss"
        >
          <X className="w-3.5 h-3.5" />
        </button>
      </div>
    </aside>
  );
};

