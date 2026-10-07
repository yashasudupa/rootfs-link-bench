/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        urbanNavy: '#0D1322',
        urbanNavySurface: '#141C2E',
        urbanTeal: '#0D9488',
        urbanTealDark: '#0F766E',
        urbanTealLight: '#CCFBF1',
        urbanMint: '#10B981',
        urbanMintLight: '#D1FAE5',
        urbanSurface: '#F6F8F9',
        urbanCard: '#FFFFFF',
        urbanCardSubtle: '#F0F4F5',
        urbanBorder: '#E2E8F0',
        urbanTextPrimary: '#0F172A',
        urbanTextSecondary: '#64748B',
        urbanTextMuted: '#94A3B8',
        urbanAmber: '#F59E0B',
        urbanAmberLight: '#FEF3C7',
        urbanRed: '#EF4444',
        urbanRedLight: '#FEE2E2',
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', '-apple-system', 'sans-serif'],
        serif: ['Newsreader', 'Georgia', 'serif'],
      },
      boxShadow: {
        'urban-sm': '0 1px 3px rgba(13, 19, 34, 0.05)',
        'urban-md': '0 4px 12px rgba(13, 19, 34, 0.08)',
        'urban-lg': '0 10px 25px rgba(13, 19, 34, 0.12)',
        'urban-glow': '0 0 20px rgba(13, 148, 136, 0.35)',
      }
    },
  },
  plugins: [],
}
