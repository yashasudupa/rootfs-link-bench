import React from 'react';
import { ArrowRight, CheckCircle, ChevronLeft } from 'lucide-react';

interface PrimaryButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  text: string;
  showArrow?: boolean;
  leadingIcon?: React.ReactNode;
  variant?: 'navy' | 'teal' | 'red';
}

export const UrbanPrimaryPillButton: React.FC<PrimaryButtonProps> = ({
  text,
  showArrow = true,
  leadingIcon,
  variant = 'navy',
  className = '',
  disabled,
  ...props
}) => {
  const bgColors = {
    navy: 'bg-urbanNavy hover:bg-urbanNavySurface text-white shadow-md shadow-urbanNavy/20',
    teal: 'bg-urbanTeal hover:bg-urbanTealDark text-white shadow-md shadow-urbanTeal/30',
    red: 'bg-urbanRed hover:bg-red-600 text-white shadow-md shadow-urbanRed/30',
  };

  return (
    <button
      disabled={disabled}
      className={`w-full h-[52px] rounded-full flex items-center justify-center font-semibold text-[15px] transition-all active:scale-[0.98] disabled:opacity-50 disabled:pointer-events-none ${bgColors[variant]} ${className}`}
      {...props}
    >
      <span className="flex items-center gap-2">
        {leadingIcon && <span className="w-4 h-4">{leadingIcon}</span>}
        <span>{text}</span>
        {showArrow && <ArrowRight className="w-4 h-4 ml-1" />}
      </span>
    </button>
  );
};

export const UrbanMintButton: React.FC<{
  text: string;
  onClick?: () => void;
  leadingIcon?: React.ReactNode;
  className?: string;
  disabled?: boolean;
}> = ({ text, onClick, leadingIcon = <CheckCircle className="w-5 h-5 text-white" />, className = '', disabled }) => {
  return (
    <button
      onClick={onClick}
      disabled={disabled}
      className={`w-full h-[52px] rounded-full bg-urbanMint hover:bg-emerald-600 text-white font-semibold text-[15px] shadow-md shadow-urbanMint/25 flex items-center justify-center gap-2 transition-all active:scale-[0.98] disabled:opacity-50 ${className}`}
    >
      {leadingIcon}
      <span>{text}</span>
    </button>
  );
};

export const UrbanSecondaryOutlinedButton: React.FC<{
  text: string;
  onClick?: () => void;
  icon?: React.ReactNode;
  className?: string;
}> = ({ text, onClick, icon, className = '' }) => {
  return (
    <button
      onClick={onClick}
      className={`w-full h-[50px] rounded-full bg-white hover:bg-urbanCardSubtle text-urbanTextPrimary border border-urbanBorder font-medium text-[14px] flex items-center justify-center gap-2 transition-all active:scale-[0.98] shadow-sm ${className}`}
    >
      {icon}
      <span>{text}</span>
    </button>
  );
};

export const UrbanStatusChip: React.FC<{
  label: string;
  color?: 'navy' | 'teal' | 'mint' | 'amber' | 'red';
  dot?: boolean;
  className?: string;
}> = ({ label, color = 'navy', dot = true, className = '' }) => {
  const styles = {
    navy: 'bg-urbanNavy text-white border-transparent',
    teal: 'bg-urbanTealLight text-urbanTealDark border-urbanTeal/30',
    mint: 'bg-urbanMintLight text-emerald-800 border-emerald-300',
    amber: 'bg-urbanAmberLight text-amber-900 border-amber-300',
    red: 'bg-urbanRedLight text-red-800 border-red-300',
  };

  const dots = {
    navy: 'bg-white',
    teal: 'bg-urbanTeal',
    mint: 'bg-urbanMint',
    amber: 'bg-urbanAmber',
    red: 'bg-urbanRed',
  };

  return (
    <span
      className={`inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider border ${styles[color]} ${className}`}
    >
      {dot && <span className={`w-1.5 h-1.5 rounded-full ${dots[color]}`} />}
      {label}
    </span>
  );
};

export const UrbanCategoryChip: React.FC<{
  label: string;
  isSelected: boolean;
  onClick: () => void;
}> = ({ label, isSelected, onClick }) => {
  return (
    <button
      onClick={onClick}
      className={`px-3.5 py-1.5 rounded-full text-xs font-semibold uppercase tracking-wider transition-all whitespace-nowrap ${
        isSelected
          ? 'bg-urbanNavy text-white shadow-sm'
          : 'bg-white text-urbanTextSecondary hover:text-urbanTextPrimary border border-urbanBorder'
      }`}
    >
      {label}
    </button>
  );
};

export const UrbanHeader: React.FC<{
  title: string;
  subtitle?: string;
  onBack?: () => void;
  actionIcon?: React.ReactNode;
  onActionClick?: () => void;
}> = ({ title, subtitle, onBack, actionIcon, onActionClick }) => {
  return (
    <header className="w-full bg-white border-b border-urbanBorder px-4 py-3 flex items-center justify-between sticky top-0 z-30 shadow-sm">
      <div className="flex items-center gap-3">
        {onBack && (
          <button
            onClick={onBack}
            className="w-9 h-9 rounded-full bg-urbanSurface border border-urbanBorder flex items-center justify-center text-urbanTextPrimary hover:bg-urbanCardSubtle transition-colors"
            title="Go back"
          >
            <ChevronLeft className="w-5 h-5" />
          </button>
        )}
        <div>
          <h1 className="text-base font-bold text-urbanNavy font-serif leading-tight">{title}</h1>
          {subtitle && <p className="text-[11px] font-semibold text-urbanTeal uppercase tracking-wider">{subtitle}</p>}
        </div>
      </div>

      {actionIcon && onActionClick && (
        <button
          onClick={onActionClick}
          className="w-9 h-9 rounded-full bg-urbanSurface border border-urbanBorder flex items-center justify-center text-urbanTextSecondary hover:text-urbanNavy hover:bg-urbanCardSubtle transition-colors"
        >
          {actionIcon}
        </button>
      )}
    </header>
  );
};
