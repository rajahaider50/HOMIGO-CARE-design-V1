/**
 * HOMIGO CARE — Tailwind CSS Configuration (Master PDF v6.0 Design Tokens, Light Mode Only)
 * Technology: Tailwind CSS via PostCSS (no CDN)
 */
import type { Config } from 'tailwindcss';

const config: Config = {
  content: ['./src/**/*.{js,ts,jsx,tsx,mdx}'],
  theme: {
    extend: {
      colors: {
        primary: '#0E7C7B',
        deep: '#0A4F4E',
        softTeal: '#E6F4F3',
        gold: '#C9A227',
        ink: '#122222',
        greyText: '#5A6B6B',
        borderTeal: '#DDE7E7',
        sectionBg: '#F5F8FA',
        successGreen: '#1E9E6A',
        warningAmber: '#E9A426',
        dangerRed: '#D64545'
      }
    }
  },
  plugins: []
};

export default config;
