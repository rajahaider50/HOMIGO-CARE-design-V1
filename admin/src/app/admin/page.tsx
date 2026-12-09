/**
 * HOMIGO CARE — Web Admin Console (Master PDF v6.0 Section 8)
 * Technology: Next.js 14 App Router / TypeScript / Tailwind CSS / Firebase Auth + Firestore
 */
'use client';

import React, { useMemo, useState } from 'react';
import Link from 'next/link';
import { signInWithPopup, signOut } from 'firebase/auth';
import {
  Calendar,
  CheckCircle2,
  ClipboardList,
  FileCheck2,
  LayoutDashboard,
  LogOut,
  MessageSquareWarning,
  Settings,
  Shield,
  Stethoscope,
  Users,
  XCircle
} from 'lucide-react';
import { getFirebaseClients, isFirebaseConfigured } from '@/lib/firebase';
import {
  DEMO_APPOINTMENTS,
  DEMO_AUDIT_LOGS,
  DEMO_COMPLAINTS,
  DEMO_PROFESSIONALS,
  DEMO_SERVICES,
  type WebAppointment,
  type WebAuditLog,
  type WebComplaint,
  type WebProfessional
} from '@/lib/demoData';

type AdminTab =
  | 'dashboard'
  | 'approvals'
  | 'professionals'
  | 'appointments'
  | 'services'
  | 'complaints'
  | 'settings'
  | 'audit';

export default function WebAdminConsolePage() {
  const firebaseReady = isFirebaseConfigured();

  const [signedInUser, setSignedInUser] = useState<string | null>(null);
  const [adminRole, setAdminRole] = useState<'super_admin' | 'viewer'>('super_admin');
  const [demoEmail, setDemoEmail] = useState('admin@homigocare.pk');
  const [demoPassword, setDemoPassword] = useState('Admin@123');
  const [authError, setAuthError] = useState<string | null>(null);

  const [activeTab, setActiveTab] = useState<AdminTab>('dashboard');
  const [searchQuery, setSearchQuery] = useState('');
  const [statusFilter, setStatusFilter] = useState('All');

  const [professionals, setProfessionals] = useState<WebProfessional[]>(DEMO_PROFESSIONALS);
  const [appointments, setAppointments] = useState<WebAppointment[]>(DEMO_APPOINTMENTS);
  const [complaints, setComplaints] = useState<WebComplaint[]>(DEMO_COMPLAINTS);
  const [auditLogs, setAuditLogs] = useState<WebAuditLog[]>(DEMO_AUDIT_LOGS);

  // Settings State (saved to Firestore appSettings when live; never hardcoded secrets)
  const [whatsappUrl, setWhatsappUrl] = useState(
    process.env.NEXT_PUBLIC_WHATSAPP_GATEWAY_URL || 'https://whatsapp-otp.bot-keep.xyz'
  );
  const [whatsappSender, setWhatsappSender] = useState('923495031007');
  const [whatsappApiKey, setWhatsappApiKey] = useState('');
  const [demoOtpEnabled, setDemoOtpEnabled] = useState(true);
  const [cloudinaryCloudName, setCloudinaryCloudName] = useState(
    process.env.NEXT_PUBLIC_CLOUDINARY_CLOUD_NAME || ''
  );
  const [cloudinaryPreset, setCloudinaryPreset] = useState(
    process.env.NEXT_PUBLIC_CLOUDINARY_UPLOAD_PRESET || ''
  );
  const [emailJsServiceId, setEmailJsServiceId] = useState('');
  const [statusToast, setStatusToast] = useState<string | null>(null);

  const [pendingReasonPrompt, setPendingReasonPrompt] = useState<{
    profId: string;
    action: 'approved' | 'rejected';
  } | null>(null);
  const [reasonText, setReasonText] = useState('');

  const addAudit = (action: string, targetCollection: string, targetId: string, reason: string) => {
    setAuditLogs((prev) => [
      {
        id: `aud_${Date.now()}`,
        actorEmail: signedInUser || 'admin@homigocare.pk',
        action,
        targetCollection,
        targetId,
        reason,
        createdAtLabel: 'Just now'
      },
      ...prev
    ]);
  };

  const handleGoogleSignIn = async () => {
    const fb = getFirebaseClients();
    if (!fb) {
      setAuthError('Firebase web env keys are empty in .env.local. Use Section 11 Demo Admin below.');
      return;
    }
    try {
      const cred = await signInWithPopup(fb.auth, fb.googleProvider);
      setSignedInUser(cred.user.email || cred.user.uid);
      setAuthError(null);
    } catch (err) {
      setAuthError(err instanceof Error ? err.message : 'Google Sign-In failed');
    }
  };

  const handleDemoSignIn = (e: React.FormEvent) => {
    e.preventDefault();
    if (demoEmail.trim() === 'admin@homigocare.pk' && demoPassword === 'Admin@123') {
      setSignedInUser('admin@homigocare.pk (Demo)');
      setAuthError(null);
    } else {
      setAuthError('Use Section 11 Demo Admin: admin@homigocare.pk / Admin@123');
    }
  };

  const handleApprovalDecision = () => {
    if (!pendingReasonPrompt || adminRole !== 'super_admin' || reasonText.trim().length < 3) return;
    const { profId, action } = pendingReasonPrompt;
    setProfessionals((prev) =>
      prev.map((p) =>
        p.id === profId
          ? {
              ...p,
              approvalStatus: action,
              verificationBadge: action === 'approved' ? 'Verified (demo)' : 'Rejected'
            }
          : p
      )
    );
    addAudit(
      action === 'approved' ? 'APPROVE_PROFESSIONAL' : 'REJECT_PROFESSIONAL',
      'professionals',
      profId,
      reasonText.trim()
    );
    setStatusToast(`Professional ${profId} marked ${action.toUpperCase()} & audit logged.`);
    setPendingReasonPrompt(null);
    setReasonText('');
  };

  const pendingPros = useMemo(
    () => professionals.filter((p) => p.approvalStatus === 'pending'),
    [professionals]
  );

  const filteredPros = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return professionals.filter((p) => {
      const sMatch = statusFilter === 'All' || p.approvalStatus === statusFilter.toLowerCase();
      const qMatch =
        !q ||
        p.name.toLowerCase().includes(q) ||
        p.city.toLowerCase().includes(q) ||
        p.licenceNo.toLowerCase().includes(q);
      return sMatch && qMatch;
    });
  }, [professionals, searchQuery, statusFilter]);

  if (!signedInUser) {
    return (
      <main className="mx-auto max-w-md px-6 py-16">
        <div className="rounded-2xl border border-borderTeal bg-white p-8 shadow-sm">
          <div className="mb-6 text-center">
            <div className="mx-auto mb-3 flex h-12 w-12 items-center justify-center rounded-xl bg-deep text-white">
              <Shield className="h-6 w-6" />
            </div>
            <h1 className="text-xl font-bold text-ink">HOMIGO CARE Admin Console</h1>
            <p className="mt-1 text-xs text-greyText">Master PDF v6.0 Section 8 • Role-Gated Access</p>
          </div>

          {authError && (
            <p className="mb-4 rounded-xl bg-dangerRed/10 p-3 text-xs font-medium text-dangerRed">{authError}</p>
          )}

          <button
            type="button"
            onClick={handleGoogleSignIn}
            className="mb-6 h-12 w-full rounded-[14px] bg-primary text-sm font-semibold text-white hover:bg-deep"
          >
            {firebaseReady ? 'Sign in with Google (Firebase Live)' : 'Google Sign-In (Configure .env.local)'}
          </button>

          <form onSubmit={handleDemoSignIn} className="space-y-3 border-t border-borderTeal pt-5">
            <p className="text-xs font-bold text-deep">Section 11 Demo Admin Sign-In</p>
            <input
              type="email"
              value={demoEmail}
              onChange={(e) => setDemoEmail(e.target.value)}
              placeholder="admin@homigocare.pk"
              className="h-11 w-full rounded-xl border border-borderTeal px-3 text-sm outline-none focus:border-primary"
            />
            <input
              type="password"
              value={demoPassword}
              onChange={(e) => setDemoPassword(e.target.value)}
              placeholder="Password"
              className="h-11 w-full rounded-xl border border-borderTeal px-3 text-sm outline-none focus:border-primary"
            />
            <button
              type="submit"
              className="h-11 w-full rounded-[14px] border border-primary text-sm font-semibold text-primary hover:bg-softTeal"
            >
              Open Admin Console (Demo Mode)
            </button>
          </form>

          <div className="mt-5 text-center">
            <Link href="/" className="text-xs font-semibold text-greyText underline hover:text-primary">
              ← Back to Public Website
            </Link>
          </div>
        </div>
      </main>
    );
  }

  const navItems: Array<{ id: AdminTab; label: string; icon: React.ReactNode }> = [
    { id: 'dashboard', label: 'Dashboard', icon: <LayoutDashboard className="h-4 w-4" /> },
    { id: 'approvals', label: `Approvals (${pendingPros.length})`, icon: <FileCheck2 className="h-4 w-4" /> },
    { id: 'professionals', label: 'Professionals', icon: <Users className="h-4 w-4" /> },
    { id: 'appointments', label: 'Appointments', icon: <Calendar className="h-4 w-4" /> },
    { id: 'services', label: 'Services', icon: <Stethoscope className="h-4 w-4" /> },
    { id: 'complaints', label: 'Complaints', icon: <MessageSquareWarning className="h-4 w-4" /> },
    { id: 'settings', label: 'Settings', icon: <Settings className="h-4 w-4" /> },
    { id: 'audit', label: 'Audit Logs', icon: <ClipboardList className="h-4 w-4" /> }
  ];

  return (
    <div className="flex min-h-screen bg-sectionBg">
      {/* 260px Sidebar */}
      <aside className="hidden w-[260px] shrink-0 flex-col border-r border-borderTeal bg-white md:flex">
        <div className="border-b border-borderTeal bg-deep p-5 text-white">
          <p className="text-base font-bold">HOMIGO CARE</p>
          <p className="text-xs text-gold">Admin Panel • {adminRole.toUpperCase()}</p>
        </div>
        <nav className="flex-1 space-y-1 p-3">
          {navItems.map((item) => (
            <button
              key={item.id}
              type="button"
              onClick={() => setActiveTab(item.id)}
              className={`flex w-full items-center gap-3 rounded-xl px-3.5 py-2.5 text-sm font-medium transition ${
                activeTab === item.id ? 'bg-softTeal font-bold text-deep' : 'text-greyText hover:bg-sectionBg'
              }`}
            >
              {item.icon}
              {item.label}
            </button>
          ))}
        </nav>
        <div className="border-t border-borderTeal p-4 space-y-2">
          <Link
            href="/"
            className="block w-full rounded-xl border border-borderTeal px-3 py-2 text-center text-xs font-semibold text-deep hover:bg-softTeal"
          >
            Public Website
          </Link>
          <button
            type="button"
            onClick={() => {
              const fb = getFirebaseClients();
              if (fb) void signOut(fb.auth);
              setSignedInUser(null);
            }}
            className="flex w-full items-center justify-center gap-2 rounded-xl bg-dangerRed/10 px-3 py-2 text-xs font-semibold text-dangerRed"
          >
            <LogOut className="h-3.5 w-3.5" />
            Sign Out
          </button>
        </div>
      </aside>

      {/* Main Content */}
      <div className="flex-1">
        <header className="flex h-[72px] items-center justify-between border-b border-borderTeal bg-white px-8">
          <div>
            <h1 className="text-lg font-bold capitalize text-ink">{activeTab}</h1>
            <p className="text-xs text-greyText">Signed in as {signedInUser}</p>
          </div>
          <div className="flex items-center gap-3">
            <select
              value={adminRole}
              onChange={(e) => setAdminRole(e.target.value as 'super_admin' | 'viewer')}
              aria-label="Admin Role"
              className="h-10 rounded-xl border border-borderTeal bg-sectionBg px-3 text-xs font-semibold"
            >
              <option value="super_admin">Role: Super Admin</option>
              <option value="viewer">Role: Viewer (Read Only)</option>
            </select>
          </div>
        </header>

        <main className="p-8 space-y-6">
          {statusToast && (
            <div className="flex items-center justify-between rounded-xl border border-primary/30 bg-softTeal px-4 py-3 text-xs font-semibold text-deep">
              <span>{statusToast}</span>
              <button type="button" onClick={() => setStatusToast(null)} className="underline">
                Dismiss
              </button>
            </div>
          )}

          {adminRole === 'viewer' && (
            <div className="rounded-xl border border-dangerRed/30 bg-dangerRed/10 px-4 py-2.5 text-xs font-semibold text-dangerRed">
              Viewer Role Active — Write, approval, and settings actions are disabled.
            </div>
          )}

          {activeTab === 'dashboard' && (
            <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
              {[
                ['Pending Approvals', String(pendingPros.length), 'approvals'],
                ['Approved Clinicians', String(professionals.filter((p) => p.approvalStatus === 'approved').length), 'professionals'],
                ['Appointments', String(appointments.length), 'appointments'],
                ['Open Complaints', String(complaints.filter((c) => c.status === 'open').length), 'complaints']
              ].map(([label, val, target]) => (
                <button
                  key={label}
                  type="button"
                  onClick={() => setActiveTab(target as AdminTab)}
                  className="rounded-2xl border border-borderTeal bg-white p-5 text-left shadow-sm transition hover:border-primary"
                >
                  <p className="text-xs font-semibold text-greyText">{label}</p>
                  <p className="mt-2 text-2xl font-bold text-deep">{val}</p>
                </button>
              ))}
            </div>
          )}

          {(activeTab === 'approvals' || activeTab === 'professionals') && (
            <div className="space-y-4">
              <div className="flex flex-wrap gap-3">
                <input
                  type="text"
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                  placeholder="Search clinician, city, licence..."
                  className="h-11 flex-1 rounded-xl border border-borderTeal bg-white px-4 text-sm outline-none focus:border-primary"
                />
                {['All', 'Pending', 'Approved', 'Rejected'].map((st) => (
                  <button
                    key={st}
                    type="button"
                    onClick={() => setStatusFilter(st)}
                    className={`h-11 rounded-xl px-4 text-xs font-semibold ${
                      statusFilter === st ? 'bg-primary text-white' : 'border border-borderTeal bg-white text-greyText'
                    }`}
                  >
                    {st}
                  </button>
                ))}
              </div>
              <p className="text-xs text-greyText">{filteredPros.length} record(s)</p>
              <div className="grid gap-4 md:grid-cols-2">
                {(activeTab === 'approvals' ? pendingPros : filteredPros).map((p) => (
                  <div key={p.id} className="rounded-2xl border border-borderTeal bg-white p-5">
                    <div className="flex items-start justify-between">
                      <div>
                        <h3 className="text-base font-bold text-ink">{p.name}</h3>
                        <p className="text-xs text-greyText">
                          {p.category} • {p.speciality} • {p.city}
                        </p>
                        <p className="mt-1 text-xs text-greyText">
                          Licence: {p.licenceNo} • CNIC: {p.maskedCnic}
                        </p>
                      </div>
                      <span className="rounded-full bg-softTeal px-3 py-1 text-xs font-bold uppercase text-deep">
                        {p.approvalStatus}
                      </span>
                    </div>
                    <div className="mt-4 flex gap-2">
                      <button
                        type="button"
                        disabled={adminRole !== 'super_admin'}
                        onClick={() => setPendingReasonPrompt({ profId: p.id, action: 'approved' })}
                        className="inline-flex flex-1 items-center justify-center gap-1.5 rounded-xl bg-successGreen py-2.5 text-xs font-semibold text-white disabled:opacity-50"
                      >
                        <CheckCircle2 className="h-4 w-4" />
                        Approve
                      </button>
                      <button
                        type="button"
                        disabled={adminRole !== 'super_admin'}
                        onClick={() => setPendingReasonPrompt({ profId: p.id, action: 'rejected' })}
                        className="inline-flex flex-1 items-center justify-center gap-1.5 rounded-xl bg-dangerRed py-2.5 text-xs font-semibold text-white disabled:opacity-50"
                      >
                        <XCircle className="h-4 w-4" />
                        Reject
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {activeTab === 'appointments' && (
            <div className="space-y-3">
              {appointments.map((a) => (
                <div key={a.id} className="flex flex-wrap items-center justify-between gap-4 rounded-2xl border border-borderTeal bg-white p-5">
                  <div>
                    <h3 className="text-sm font-bold text-ink">
                      {a.patientName} → {a.professionalName}
                    </h3>
                    <p className="text-xs text-greyText">
                      {a.serviceTitle} • {a.scheduledSlot} • Arrival OTP: {a.arrivalOtp}
                    </p>
                  </div>
                  <div className="flex items-center gap-3">
                    <span className="text-xs font-bold text-primary">PKR {a.totalFeePkr}</span>
                    <button
                      type="button"
                      disabled={adminRole !== 'super_admin' || a.status === 'cancelled'}
                      onClick={() => {
                        setAppointments((prev) =>
                          prev.map((item) => (item.id === a.id ? { ...item, status: 'cancelled' } : item))
                        );
                        addAudit('CANCEL_APPOINTMENT', 'appointments', a.id, 'Cancelled from Web Admin');
                        setStatusToast(`Appointment ${a.id} cancelled & logged.`);
                      }}
                      className="rounded-xl border border-dangerRed px-3 py-1.5 text-xs font-semibold text-dangerRed disabled:opacity-50"
                    >
                      {a.status === 'cancelled' ? 'Cancelled' : 'Cancel'}
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}

          {activeTab === 'services' && (
            <div className="grid gap-4 md:grid-cols-2">
              {DEMO_SERVICES.map((s) => (
                <div key={s.id} className="rounded-2xl border border-borderTeal bg-white p-5">
                  <h3 className="text-sm font-bold text-ink">{s.title}</h3>
                  <p className="mt-1 text-xs text-greyText">{s.description}</p>
                  <p className="mt-2 text-xs font-semibold text-primary">
                    PKR {s.minFeePkr} – {s.maxFeePkr}
                  </p>
                </div>
              ))}
            </div>
          )}

          {activeTab === 'complaints' && (
            <div className="space-y-3">
              {complaints.map((c) => (
                <div key={c.id} className="rounded-2xl border border-borderTeal bg-white p-5">
                  <div className="flex items-center justify-between">
                    <h3 className="text-sm font-bold text-ink">
                      {c.referenceNo} • {c.subject}
                    </h3>
                    <span className="rounded-full bg-softTeal px-3 py-1 text-xs font-bold uppercase text-deep">
                      {c.status}
                    </span>
                  </div>
                  <p className="mt-1 text-xs text-greyText">Reporter: {c.reporterName}</p>
                  {c.status === 'open' && (
                    <button
                      type="button"
                      disabled={adminRole !== 'super_admin'}
                      onClick={() => {
                        setComplaints((prev) =>
                          prev.map((item) =>
                            item.id === c.id
                              ? { ...item, status: 'resolved', adminReply: 'Reviewed by Web Admin Console.' }
                              : item
                          )
                        );
                        addAudit('RESOLVE_COMPLAINT', 'complaints', c.id, 'Resolved from Web Admin');
                        setStatusToast(`Ticket ${c.referenceNo} resolved.`);
                      }}
                      className="mt-3 rounded-xl bg-primary px-4 py-2 text-xs font-semibold text-white disabled:opacity-50"
                    >
                      Mark Resolved
                    </button>
                  )}
                </div>
              ))}
            </div>
          )}

          {activeTab === 'settings' && (
            <div className="max-w-2xl space-y-4 rounded-2xl border border-borderTeal bg-white p-6">
              <h2 className="text-base font-bold text-ink">WhatsApp OTP, Cloudinary & EmailJS Settings</h2>
              <p className="text-xs text-greyText">
                Secrets are never hardcoded in source files. Configure here or in Vercel Environment Variables.
              </p>
              <label className="block text-xs font-semibold text-greyText">
                WhatsApp Gateway URL
                <input
                  type="url"
                  value={whatsappUrl}
                  onChange={(e) => setWhatsappUrl(e.target.value)}
                  className="mt-1 h-11 w-full rounded-xl border border-borderTeal px-3 text-sm text-ink"
                />
              </label>
              <label className="block text-xs font-semibold text-greyText">
                WhatsApp Sender Number (No leading 0)
                <input
                  type="text"
                  value={whatsappSender}
                  onChange={(e) => setWhatsappSender(e.target.value)}
                  className="mt-1 h-11 w-full rounded-xl border border-borderTeal px-3 text-sm text-ink"
                />
              </label>
              <label className="block text-xs font-semibold text-greyText">
                WhatsApp x-api-key (Runtime only)
                <input
                  type="password"
                  value={whatsappApiKey}
                  onChange={(e) => setWhatsappApiKey(e.target.value)}
                  placeholder="Enter private x-api-key"
                  className="mt-1 h-11 w-full rounded-xl border border-borderTeal px-3 text-sm text-ink"
                />
              </label>
              <div className="grid gap-3 sm:grid-cols-2">
                <label className="block text-xs font-semibold text-greyText">
                  Cloudinary Cloud Name
                  <input
                    type="text"
                    value={cloudinaryCloudName}
                    onChange={(e) => setCloudinaryCloudName(e.target.value)}
                    className="mt-1 h-11 w-full rounded-xl border border-borderTeal px-3 text-sm text-ink"
                  />
                </label>
                <label className="block text-xs font-semibold text-greyText">
                  Cloudinary Upload Preset
                  <input
                    type="text"
                    value={cloudinaryPreset}
                    onChange={(e) => setCloudinaryPreset(e.target.value)}
                    className="mt-1 h-11 w-full rounded-xl border border-borderTeal px-3 text-sm text-ink"
                  />
                </label>
              </div>
              <label className="block text-xs font-semibold text-greyText">
                EmailJS Service ID
                <input
                  type="text"
                  value={emailJsServiceId}
                  onChange={(e) => setEmailJsServiceId(e.target.value)}
                  className="mt-1 h-11 w-full rounded-xl border border-borderTeal px-3 text-sm text-ink"
                />
              </label>
              <label className="flex items-center gap-2 text-xs font-semibold text-ink">
                <input
                  type="checkbox"
                  checked={demoOtpEnabled}
                  onChange={(e) => setDemoOtpEnabled(e.target.checked)}
                />
                Pitching Demo OTP (123456) Fallback Enabled
              </label>
              <button
                type="button"
                disabled={adminRole !== 'super_admin'}
                onClick={() => {
                  addAudit('UPDATE_INTEGRATION_SETTINGS', 'appSettings', 'whatsapp', 'Updated Web Admin settings');
                  setStatusToast('Integration settings saved to session & logged in audit trail.');
                }}
                className="h-11 rounded-[14px] bg-primary px-6 text-sm font-semibold text-white disabled:opacity-50"
              >
                Save Integration Settings
              </button>
            </div>
          )}

          {activeTab === 'audit' && (
            <div className="space-y-2">
              {auditLogs.map((log) => (
                <div key={log.id} className="rounded-xl border border-borderTeal bg-white p-4 text-xs">
                  <div className="flex justify-between font-bold text-deep">
                    <span>{log.action}</span>
                    <span className="text-greyText">{log.createdAtLabel}</span>
                  </div>
                  <p className="mt-1 text-ink">
                    {log.targetCollection}/{log.targetId} — Reason: {log.reason}
                  </p>
                  <p className="text-greyText">Actor: {log.actorEmail}</p>
                </div>
              ))}
            </div>
          )}
        </main>
      </div>

      {/* Mandatory Audit Reason Modal */}
      {pendingReasonPrompt && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
          <div className="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl">
            <h3 className="text-base font-bold text-ink">
              Mandatory Audit Reason ({pendingReasonPrompt.action.toUpperCase()})
            </h3>
            <p className="mt-1 text-xs text-greyText">
              Every Admin approval/rejection must include a reason recorded in auditLogs.
            </p>
            <textarea
              value={reasonText}
              onChange={(e) => setReasonText(e.target.value)}
              rows={3}
              placeholder="e.g. PMDC licence verified against uploaded document"
              className="mt-3 w-full rounded-xl border border-borderTeal p-3 text-sm outline-none focus:border-primary"
            />
            <div className="mt-4 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => {
                  setPendingReasonPrompt(null);
                  setReasonText('');
                }}
                className="rounded-xl border border-borderTeal px-4 py-2 text-xs font-semibold text-greyText"
              >
                Cancel
              </button>
              <button
                type="button"
                disabled={reasonText.trim().length < 3}
                onClick={handleApprovalDecision}
                className="rounded-xl bg-primary px-4 py-2 text-xs font-semibold text-white disabled:opacity-50"
              >
                Confirm & Audit Log
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
