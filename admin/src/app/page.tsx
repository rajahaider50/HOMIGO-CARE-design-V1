/**
 * HOMIGO CARE — Public Website (Home, Services, Approved Doctors Only, How It Works, Pricing, APK Download, Contact)
 * Technology: Next.js 14 App Router / TypeScript / Tailwind CSS / Firebase Firestore
 */
'use client';

import React, { useEffect, useMemo, useState } from 'react';
import Link from 'next/link';
import {
  CheckCircle2,
  Download,
  FilterX,
  PhoneCall,
  Search,
  ShieldCheck,
  Star,
  Stethoscope
} from 'lucide-react';
import { collection, getDocs, query, where } from 'firebase/firestore';
import { getFirebaseClients } from '@/lib/firebase';
import {
  DEMO_PROFESSIONALS,
  DEMO_SERVICES,
  type WebProfessional,
  type WebService
} from '@/lib/demoData';

export default function PublicWebsitePage() {
  const [professionals, setProfessionals] = useState<WebProfessional[]>(
    DEMO_PROFESSIONALS.filter((p) => p.approvalStatus === 'approved')
  );
  const [services, setServices] = useState<WebService[]>(DEMO_SERVICES);
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedCity, setSelectedCity] = useState('All');
  const [selectedCategory, setSelectedCategory] = useState('All');
  const [contactName, setContactName] = useState('');
  const [contactPhone, setContactPhone] = useState('');
  const [contactMessage, setContactMessage] = useState('');
  const [contactStatus, setContactStatus] = useState<string | null>(null);

  const apkUrl = process.env.NEXT_PUBLIC_ANDROID_APK_URL || '/homigo-care.apk';

  useEffect(() => {
    const fb = getFirebaseClients();
    if (!fb) return;

    (async () => {
      try {
        const proSnap = await getDocs(
          query(collection(fb.db, 'professionals'), where('approvalStatus', '==', 'approved'))
        );
        if (!proSnap.empty) {
          const livePros = proSnap.docs.map((d) => {
            const data = d.data();
            return {
              id: d.id,
              name: String(data.name ?? 'Clinician'),
              category: (data.category as WebProfessional['category']) ?? 'Doctor',
              speciality: String(data.speciality ?? ''),
              city: String(data.city ?? 'Lahore'),
              area: String(data.area ?? ''),
              experienceYears: Number(data.experienceYears ?? 0),
              feePkr: Number(data.feePkr ?? 0),
              rating: Number(data.rating ?? 4.8),
              reviewCount: Number(data.reviewCount ?? 0),
              approvalStatus: 'approved' as const,
              verificationBadge: String(data.verificationBadge ?? 'Verified (demo)'),
              licenceNo: String(data.licenceNo ?? ''),
              maskedCnic: String(data.maskedCnic ?? ''),
              homeVisitEnabled: Boolean(data.homeVisitEnabled ?? true),
              onlineEnabled: Boolean(data.onlineEnabled ?? true),
              bio: String(data.bio ?? '')
            };
          });
          setProfessionals(livePros);
        }
        const srvSnap = await getDocs(
          query(collection(fb.db, 'services'), where('active', '==', true))
        );
        if (!srvSnap.empty) {
          setServices(
            srvSnap.docs.map((d) => {
              const data = d.data();
              return {
                id: d.id,
                categoryName: String(data.categoryName ?? 'Doctor'),
                title: String(data.title ?? ''),
                description: String(data.description ?? ''),
                minFeePkr: Number(data.minFeePkr ?? 1000),
                maxFeePkr: Number(data.maxFeePkr ?? 3000),
                platformFeePkr: Number(data.platformFeePkr ?? 200),
                travelFeePkr: Number(data.travelFeePkr ?? 300),
                active: Boolean(data.active ?? true)
              };
            })
          );
        }
      } catch {
        // Fallback smoothly to Section 11 demo seed data
      }
    })();
  }, []);

  const filteredDoctors = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return professionals.filter((p) => {
      const cityMatch = selectedCity === 'All' || p.city.toLowerCase() === selectedCity.toLowerCase();
      const catMatch =
        selectedCategory === 'All' || p.category.toLowerCase() === selectedCategory.toLowerCase();
      const qMatch =
        !q ||
        p.name.toLowerCase().includes(q) ||
        p.speciality.toLowerCase().includes(q) ||
        p.area.toLowerCase().includes(q) ||
        p.city.toLowerCase().includes(q);
      return cityMatch && catMatch && qMatch;
    });
  }, [professionals, searchQuery, selectedCity, selectedCategory]);

  const handleClearFilters = () => {
    setSearchQuery('');
    setSelectedCity('All');
    setSelectedCategory('All');
  };

  const handleContactSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!contactName.trim() || !contactMessage.trim()) return;
    const ref = `HC-WEB-${Math.floor(1000 + Math.random() * 9000)}`;
    setContactStatus(`Support inquiry logged (Ref ${ref}). Prototype notice: non-emergency queries only.`);
    setContactName('');
    setContactPhone('');
    setContactMessage('');
  };

  return (
    <div className="min-h-screen bg-sectionBg text-ink">
      {/* Top Navbar */}
      <header className="sticky top-0 z-30 border-b border-borderTeal bg-white/95 backdrop-blur">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-6 py-4">
          <div className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-primary text-white">
              <Stethoscope className="h-5 w-5" />
            </div>
            <div>
              <span className="text-lg font-bold tracking-tight text-deep">HOMIGO CARE</span>
              <p className="text-xs text-greyText">Lahore • Karachi • Islamabad • Rawalpindi</p>
            </div>
          </div>
          <nav className="hidden items-center gap-6 text-sm font-medium text-greyText md:flex">
            <a href="#services" className="hover:text-primary">
              Services & Pricing
            </a>
            <a href="#doctors" className="hover:text-primary">
              Verified Clinicians
            </a>
            <a href="#how-it-works" className="hover:text-primary">
              How It Works
            </a>
            <a href="#contact" className="hover:text-primary">
              Contact
            </a>
          </nav>
          <div className="flex items-center gap-3">
            <a
              href="tel:1122"
              className="hidden items-center gap-1.5 rounded-xl bg-dangerRed/10 px-3 py-2 text-xs font-bold text-dangerRed sm:inline-flex"
            >
              <PhoneCall className="h-3.5 w-3.5" />
              1122
            </a>
            <Link
              href="/admin"
              className="rounded-xl bg-primary px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-deep"
            >
              Admin Login
            </Link>
          </div>
        </div>
      </header>

      {/* Hero Section */}
      <section className="bg-gradient-to-br from-deep to-primary px-6 py-16 text-white">
        <div className="mx-auto grid max-w-6xl gap-10 md:grid-cols-2 md:items-center">
          <div className="space-y-5">
            <span className="inline-flex items-center gap-2 rounded-full bg-white/15 px-3.5 py-1 text-xs font-semibold text-softTeal">
              <ShieldCheck className="h-4 w-4 text-gold" />
              Non-Emergency Home Healthcare Platform (Prototype)
            </span>
            <h1 className="text-3xl font-bold leading-tight md:text-5xl">
              Because Quality Medical Care Begins at Home.
            </h1>
            <p className="text-sm leading-relaxed text-softTeal md:text-base">
              Book verified home doctors, registered nurses, physiotherapists, and lab sample pickups across Pakistan
              with transparent PKR pricing, separate health-data consents, and 4-digit Arrival OTP safety.
            </p>
            <div className="flex flex-wrap gap-3 pt-2">
              <a
                href={apkUrl}
                download
                className="inline-flex items-center gap-2 rounded-[14px] bg-white px-5 py-3 text-sm font-bold text-deep shadow-sm transition hover:bg-softTeal"
              >
                <Download className="h-4 w-4" />
                Download Patient & Pro Android APK
              </a>
              <Link
                href="/admin"
                className="inline-flex items-center gap-2 rounded-[14px] border border-white/40 px-5 py-3 text-sm font-semibold text-white transition hover:bg-white/10"
              >
                Open Admin Console
              </Link>
            </div>
          </div>
          <div className="rounded-2xl border border-white/15 bg-white/10 p-6 backdrop-blur-sm">
            <h2 className="text-base font-bold text-white">Governance & Safety First</h2>
            <ul className="mt-4 space-y-3 text-sm text-softTeal">
              <li className="flex items-start gap-2.5">
                <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-gold" />
                Only Admin-approved clinicians appear in public search results.
              </li>
              <li className="flex items-start gap-2.5">
                <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-gold" />
                Mandatory Red-Flag safety check before every booking; emergencies direct immediately to Rescue 1122.
              </li>
              <li className="flex items-start gap-2.5">
                <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-gold" />
                Full fee breakup displayed upfront (Clinician + Platform + Travel Fee).
              </li>
            </ul>
          </div>
        </div>
      </section>

      {/* Services & Pricing */}
      <section id="services" className="mx-auto max-w-6xl px-6 py-14">
        <div className="mb-8 flex flex-wrap items-end justify-between gap-4">
          <div>
            <h2 className="text-2xl font-bold text-ink">Home Care Services & Pricing (Simulated)</h2>
            <p className="text-sm text-greyText">Transparent PKR fee bands configured by HOMIGO CARE Admin.</p>
          </div>
        </div>
        <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
          {services.map((srv) => (
            <div key={srv.id} className="rounded-2xl border border-borderTeal bg-white p-5 shadow-sm">
              <span className="inline-block rounded-full bg-softTeal px-3 py-1 text-xs font-semibold text-deep">
                {srv.categoryName}
              </span>
              <h3 className="mt-3 text-base font-bold text-ink">{srv.title}</h3>
              <p className="mt-1.5 text-xs leading-relaxed text-greyText">{srv.description}</p>
              <div className="mt-4 border-t border-borderTeal pt-3 text-xs text-greyText">
                <p className="font-bold text-primary">
                  PKR {srv.minFeePkr} – {srv.maxFeePkr}
                </p>
                <p>
                  Platform PKR {srv.platformFeePkr} • Travel PKR {srv.travelFeePkr}
                </p>
              </div>
            </div>
          ))}
        </div>
      </section>

      {/* Approved Doctors Directory */}
      <section id="doctors" className="bg-white py-14">
        <div className="mx-auto max-w-6xl px-6">
          <div className="mb-6">
            <h2 className="text-2xl font-bold text-ink">Approved Clinicians Directory</h2>
            <p className="text-sm text-greyText">
              Showing Admin-approved clinicians only. Pending/rejected profiles are strictly hidden.
            </p>
          </div>

          <div className="mb-6 flex flex-col gap-3 rounded-2xl border border-borderTeal bg-sectionBg p-4 md:flex-row md:items-center">
            <div className="relative flex-1">
              <Search className="absolute left-3.5 top-3.5 h-4 w-4 text-greyText" />
              <input
                type="text"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder="Search doctor, speciality, or area..."
                className="h-11 w-full rounded-xl border border-borderTeal bg-white pl-10 pr-4 text-sm outline-none focus:border-primary"
              />
            </div>
            <select
              value={selectedCity}
              onChange={(e) => setSelectedCity(e.target.value)}
              aria-label="Filter by city"
              className="h-11 rounded-xl border border-borderTeal bg-white px-3 text-sm outline-none focus:border-primary"
            >
              {['All', 'Lahore', 'Karachi', 'Islamabad', 'Rawalpindi'].map((c) => (
                <option key={c} value={c}>
                  City: {c}
                </option>
              ))}
            </select>
            <select
              value={selectedCategory}
              onChange={(e) => setSelectedCategory(e.target.value)}
              aria-label="Filter by category"
              className="h-11 rounded-xl border border-borderTeal bg-white px-3 text-sm outline-none focus:border-primary"
            >
              {['All', 'Doctor', 'Nurse', 'Physio', 'Caregiver'].map((cat) => (
                <option key={cat} value={cat}>
                  Category: {cat}
                </option>
              ))}
            </select>
            {(searchQuery || selectedCity !== 'All' || selectedCategory !== 'All') && (
              <button
                type="button"
                onClick={handleClearFilters}
                className="inline-flex h-11 items-center justify-center gap-1.5 rounded-xl border border-primary px-4 text-xs font-semibold text-primary hover:bg-softTeal"
              >
                <FilterX className="h-4 w-4" />
                Clear Filters
              </button>
            )}
          </div>

          <p className="mb-4 text-xs font-semibold text-greyText">
            {filteredDoctors.length} verified clinician(s) found
          </p>

          {filteredDoctors.length === 0 ? (
            <div className="rounded-2xl border border-borderTeal bg-sectionBg p-10 text-center">
              <p className="text-base font-semibold text-ink">No results found — clear filters to view all</p>
              <button
                type="button"
                onClick={handleClearFilters}
                className="mt-3 rounded-[14px] bg-primary px-5 py-2.5 text-sm font-semibold text-white"
              >
                Clear Filters
              </button>
            </div>
          ) : (
            <div className="grid gap-5 md:grid-cols-3">
              {filteredDoctors.map((doc) => (
                <div key={doc.id} className="rounded-2xl border border-borderTeal bg-white p-5 shadow-sm">
                  <div className="flex items-start justify-between gap-2">
                    <div>
                      <h3 className="text-base font-bold text-ink">{doc.name}</h3>
                      <p className="text-xs text-greyText">
                        {doc.category} • {doc.speciality}
                      </p>
                    </div>
                    <span className="inline-flex items-center gap-1 rounded-full bg-softTeal px-2.5 py-1 text-xs font-bold text-deep">
                      <Star className="h-3.5 w-3.5 fill-gold text-gold" />
                      {doc.rating.toFixed(1)}
                    </span>
                  </div>
                  <p className="mt-3 text-xs leading-relaxed text-greyText">{doc.bio}</p>
                  <div className="mt-4 flex flex-wrap gap-2 text-xs">
                    <span className="rounded-full bg-successGreen/10 px-2.5 py-1 font-semibold text-successGreen">
                      {doc.verificationBadge}
                    </span>
                    <span className="rounded-full bg-sectionBg px-2.5 py-1 text-greyText">
                      {doc.city} ({doc.area})
                    </span>
                  </div>
                  <div className="mt-4 flex items-center justify-between border-t border-borderTeal pt-3 text-sm">
                    <span className="font-bold text-primary">PKR {doc.feePkr}</span>
                    <a
                      href={apkUrl}
                      download
                      className="text-xs font-semibold text-deep underline hover:text-primary"
                    >
                      Book via App
                    </a>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </section>

      {/* How It Works */}
      <section id="how-it-works" className="mx-auto max-w-6xl px-6 py-14">
        <h2 className="mb-8 text-2xl font-bold text-ink">How HOMIGO CARE Works</h2>
        <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
          {[
            ['1. WhatsApp OTP Login', 'Sign in safely via WhatsApp OTP with EN, Roman Urdu & Urdu RTL support.'],
            ['2. Filter Verified Staff', 'Filter by speciality, city, gender preference, PKR fee band & language.'],
            ['3. Red-Flag & Fee Breakup', 'Complete pre-visit symptom check and confirm upfront simulated fee breakup.'],
            ['4. 4-Digit Arrival OTP', 'Clinician verifies your 4-digit OTP at arrival before starting the visit.']
          ].map(([title, desc]) => (
            <div key={title} className="rounded-2xl border border-borderTeal bg-white p-5">
              <h3 className="text-sm font-bold text-deep">{title}</h3>
              <p className="mt-2 text-xs leading-relaxed text-greyText">{desc}</p>
            </div>
          ))}
        </div>
      </section>

      {/* Contact & APK Footer */}
      <section id="contact" className="border-t border-borderTeal bg-white py-14">
        <div className="mx-auto grid max-w-6xl gap-10 px-6 md:grid-cols-2">
          <div>
            <h2 className="text-2xl font-bold text-ink">Contact Support & Prototype Inquiry</h2>
            <p className="mt-2 text-sm text-greyText">
              Need help with APK testing, Admin onboarding, or feedback? Submit a non-emergency support ticket.
            </p>
            <div className="mt-6 rounded-2xl border border-dangerRed/25 bg-dangerRed/5 p-5">
              <p className="text-sm font-bold text-dangerRed">Emergency Notice — Rescue 1122</p>
              <p className="mt-1 text-xs text-ink">
                HOMIGO CARE is NOT an emergency ambulance or rapid trauma dispatch service. Call Rescue 1122 directly
                for urgent emergencies.
              </p>
              <a
                href="tel:1122"
                className="mt-3 inline-flex items-center gap-2 rounded-xl bg-dangerRed px-4 py-2 text-xs font-bold text-white"
              >
                <PhoneCall className="h-3.5 w-3.5" />
                Call Rescue 1122
              </a>
            </div>
          </div>

          <form onSubmit={handleContactSubmit} className="space-y-4 rounded-2xl border border-borderTeal bg-sectionBg p-6">
            <input
              type="text"
              value={contactName}
              onChange={(e) => setContactName(e.target.value)}
              placeholder="Your Name"
              required
              className="h-12 w-full rounded-xl border border-borderTeal bg-white px-4 text-sm outline-none focus:border-primary"
            />
            <input
              type="tel"
              value={contactPhone}
              onChange={(e) => setContactPhone(e.target.value)}
              placeholder="Mobile Number (e.g. 0300-1234567)"
              className="h-12 w-full rounded-xl border border-borderTeal bg-white px-4 text-sm outline-none focus:border-primary"
            />
            <textarea
              value={contactMessage}
              onChange={(e) => setContactMessage(e.target.value)}
              placeholder="How can our team help?"
              rows={3}
              required
              className="w-full rounded-xl border border-borderTeal bg-white p-4 text-sm outline-none focus:border-primary"
            />
            <button
              type="submit"
              className="h-12 w-full rounded-[14px] bg-primary text-sm font-semibold text-white transition hover:bg-deep"
            >
              Send Support Message
            </button>
            {contactStatus && (
              <p className="rounded-xl bg-successGreen/10 p-3 text-xs font-medium text-successGreen">
                {contactStatus}
              </p>
            )}
          </form>
        </div>
      </section>
    </div>
  );
}
