/**
 * HOMIGO CARE — Shared TypeScript Domain Types & Section 11 Fictional Demo Data
 * Technology: TypeScript (strict mode)
 */
export interface WebProfessional {
  id: string;
  name: string;
  category: 'Doctor' | 'Nurse' | 'Physio' | 'Caregiver';
  speciality: string;
  city: string;
  area: string;
  experienceYears: number;
  feePkr: number;
  rating: number;
  reviewCount: number;
  approvalStatus: 'approved' | 'pending' | 'rejected';
  verificationBadge: string;
  licenceNo: string;
  maskedCnic: string;
  homeVisitEnabled: boolean;
  onlineEnabled: boolean;
  bio: string;
}

export interface WebService {
  id: string;
  categoryName: string;
  title: string;
  description: string;
  minFeePkr: number;
  maxFeePkr: number;
  platformFeePkr: number;
  travelFeePkr: number;
  active: boolean;
}

export interface WebAppointment {
  id: string;
  patientName: string;
  professionalName: string;
  serviceTitle: string;
  city: string;
  scheduledSlot: string;
  status: 'pending' | 'confirmed' | 'on_way' | 'arrived' | 'in_progress' | 'completed' | 'cancelled';
  arrivalOtp: string;
  totalFeePkr: number;
  paymentMethod: string;
}

export interface WebComplaint {
  id: string;
  referenceNo: string;
  reporterName: string;
  subject: string;
  status: 'open' | 'resolved' | 'closed';
  adminReply: string;
}

export interface WebAuditLog {
  id: string;
  actorEmail: string;
  action: string;
  targetCollection: string;
  targetId: string;
  reason: string;
  createdAtLabel: string;
}

export const DEMO_PROFESSIONALS: WebProfessional[] = [
  {
    id: 'prof_ayesha_khan',
    name: 'Dr. Ayesha Khan (Demo)',
    category: 'Doctor',
    speciality: 'General Physician',
    city: 'Lahore',
    area: 'Gulberg III',
    experienceYears: 8,
    feePkr: 2500,
    rating: 4.9,
    reviewCount: 42,
    approvalStatus: 'approved',
    verificationBadge: 'Verified (demo)',
    licenceNo: 'PMDC-54912-P (Demo)',
    maskedCnic: '35202-*******-2',
    homeVisitEnabled: true,
    onlineEnabled: true,
    bio: 'Home primary care consultations, chronic disease follow-up, and vitals review in Lahore.'
  },
  {
    id: 'prof_nadia_hussain',
    name: 'Nadia Hussain, RN (Demo)',
    category: 'Nurse',
    speciality: 'Home Nursing & IV Care',
    city: 'Karachi',
    area: 'Clifton Block 5',
    experienceYears: 6,
    feePkr: 1800,
    rating: 4.8,
    reviewCount: 31,
    approvalStatus: 'approved',
    verificationBadge: 'Verified (demo)',
    licenceNo: 'PNC-88120-S (Demo)',
    maskedCnic: '42301-*******-6',
    homeVisitEnabled: true,
    onlineEnabled: false,
    bio: 'Post-operative wound dressing, injections, and elderly vitals monitoring at home.'
  },
  {
    id: 'prof_hamza_tariq',
    name: 'Hamza Tariq, DPT (Demo)',
    category: 'Physio',
    speciality: 'Orthopedic & Neuro Rehab',
    city: 'Islamabad',
    area: 'F-7 Markaz',
    experienceYears: 7,
    feePkr: 2200,
    rating: 4.8,
    reviewCount: 24,
    approvalStatus: 'approved',
    verificationBadge: 'Verified (demo)',
    licenceNo: 'PPTA-3091-ISB (Demo)',
    maskedCnic: '61101-*******-7',
    homeVisitEnabled: true,
    onlineEnabled: true,
    bio: 'Home stroke rehabilitation, post-fracture mobility sessions, and posture therapy.'
  },
  {
    id: 'prof_sara_malik',
    name: 'Dr. Sara Malik (Demo)',
    category: 'Doctor',
    speciality: 'Family Medicine',
    city: 'Lahore',
    area: 'DHA Phase 5',
    experienceYears: 5,
    feePkr: 2300,
    rating: 4.7,
    reviewCount: 9,
    approvalStatus: 'pending',
    verificationBadge: 'Pending',
    licenceNo: 'PMDC-61204-P (Demo)',
    maskedCnic: '35201-*******-4',
    homeVisitEnabled: true,
    onlineEnabled: true,
    bio: 'Awaiting Admin credential approval for Lahore DHA Phase 5 home visits.'
  },
  {
    id: 'prof_bilal_caregiver',
    name: 'Bilal Ahmed (Demo)',
    category: 'Caregiver',
    speciality: 'Elderly Mobility Support',
    city: 'Rawalpindi',
    area: 'Bahria Town',
    experienceYears: 4,
    feePkr: 1500,
    rating: 4.6,
    reviewCount: 6,
    approvalStatus: 'pending',
    verificationBadge: 'Pending',
    licenceNo: 'CERT-RWP-204 (Demo)',
    maskedCnic: '37405-*******-1',
    homeVisitEnabled: true,
    onlineEnabled: false,
    bio: 'Awaiting Admin credential review for assisted daily home support.'
  }
];

export const DEMO_SERVICES: WebService[] = [
  {
    id: 'srv_gp_home',
    categoryName: 'Doctor',
    title: 'General Physician Home Visit',
    description: 'In-home non-emergency consultation, vitals assessment, and care plan.',
    minFeePkr: 2000,
    maxFeePkr: 3500,
    platformFeePkr: 200,
    travelFeePkr: 300,
    active: true
  },
  {
    id: 'srv_nursing_care',
    categoryName: 'Nurse',
    title: 'Post-Op Wound Dressing & Nursing',
    description: 'Sterile dressing changes, vitals checks, and catheter/IV maintenance.',
    minFeePkr: 1500,
    maxFeePkr: 2800,
    platformFeePkr: 150,
    travelFeePkr: 250,
    active: true
  },
  {
    id: 'srv_physio_rehab',
    categoryName: 'Physio',
    title: 'Home Physiotherapy Session',
    description: '45-minute mobility and pain rehabilitation session with DPT clinician.',
    minFeePkr: 1800,
    maxFeePkr: 3000,
    platformFeePkr: 180,
    travelFeePkr: 250,
    active: true
  },
  {
    id: 'srv_lab_sample',
    categoryName: 'Lab',
    title: 'Home Blood & Lab Sample Collection',
    description: 'Scheduled phlebotomy pickup with digital report delivery.',
    minFeePkr: 800,
    maxFeePkr: 2200,
    platformFeePkr: 100,
    travelFeePkr: 200,
    active: true
  }
];

export const DEMO_APPOINTMENTS: WebAppointment[] = [
  {
    id: 'appt_1001',
    patientName: 'Ali Raza (Demo)',
    professionalName: 'Dr. Ayesha Khan (Demo)',
    serviceTitle: 'General Physician Home Visit',
    city: 'Lahore',
    scheduledSlot: 'Today, 04:30 PM',
    status: 'confirmed',
    arrivalOtp: '4821',
    totalFeePkr: 3000,
    paymentMethod: 'Cash on Visit'
  },
  {
    id: 'appt_1002',
    patientName: 'Ali Raza (Demo)',
    professionalName: 'Dr. Ayesha Khan (Demo)',
    serviceTitle: 'Post-Follow-up Vitals Check',
    city: 'Lahore',
    scheduledSlot: 'Yesterday, 11:00 AM',
    status: 'completed',
    arrivalOtp: '7190',
    totalFeePkr: 2700,
    paymentMethod: 'JazzCash (Simulated)'
  }
];

export const DEMO_COMPLAINTS: WebComplaint[] = [
  {
    id: 'cmp_1',
    referenceNo: 'HC-CMP-1042',
    reporterName: 'Ali Raza (Demo)',
    subject: 'Clarification on Home Travel Fee',
    status: 'open',
    adminReply: ''
  }
];

export const DEMO_AUDIT_LOGS: WebAuditLog[] = [
  {
    id: 'aud_1',
    actorEmail: 'admin@homigocare.pk',
    action: 'APPROVE_PROFESSIONAL',
    targetCollection: 'professionals',
    targetId: 'prof_ayesha_khan',
    reason: 'PMDC licence verified (Demo seed)',
    createdAtLabel: 'Seeded'
  }
];
