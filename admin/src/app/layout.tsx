/**
 * HOMIGO CARE — Next.js Root Layout (Bundled Next Font + Safety Notice)
 * Technology: Next.js 14 App Router / TypeScript
 */
import type { Metadata } from 'next';
import { Inter, Plus_Jakarta_Sans } from 'next/font/google';
import './globals.css';

const plusJakarta = Plus_Jakarta_Sans({
  subsets: ['latin'],
  weight: ['600', '700'],
  variable: '--font-heading'
});

const inter = Inter({
  subsets: ['latin'],
  weight: ['400', '500', '600'],
  variable: '--font-body'
});

export const metadata: Metadata = {
  title: 'HOMIGO CARE — Pakistan Home Healthcare Platform (Prototype)',
  description:
    'Trusted non-emergency home doctors, nursing, physiotherapy, and lab support in Lahore, Karachi, Islamabad, and Rawalpindi.'
};

export default function RootLayout({
  children
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en" className={`${plusJakarta.variable} ${inter.variable}`}>
      <body className="min-h-screen bg-sectionBg font-sans text-ink antialiased">
        <div className="border-b border-warningAmber/30 bg-[#FEF6E6] px-4 py-2 text-center text-xs font-medium text-ink">
          Prototype — Not real medical advice • Fictional demo data only • For emergencies call{' '}
          <a href="tel:1122" className="font-bold text-dangerRed underline">
            Rescue 1122
          </a>{' '}
          (HOMIGO CARE is not an emergency response service).
        </div>
        {children}
      </body>
    </html>
  );
}
