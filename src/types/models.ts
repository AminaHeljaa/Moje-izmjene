export type RoleName = 'ADMIN' | 'EMPLOYEE';

export type TrainingStatus = 'ACTIVE' | 'COMPLETED' | 'DROPPED';

export type LessonType = 'THEORY' | 'PRACTICAL';

export type LessonStatus = 'SCHEDULED' | 'COMPLETED' | 'CANCELLED';

export type ExamType = 'THEORY' | 'FIRST_AID' | 'PRACTICAL';

export type ExamResult = 'PASSED' | 'FAILED' | 'SCHEDULED' | 'POSTPONED';

export type DocumentStatus = 'SUBMITTED' | 'MISSING';

export interface User {
  userId: number;
  username: string;
  password: string;
  displayName: string;
  email: string;
  roleName: RoleName;
  active: boolean;
  lastLogin: string;
}

export interface Instructor {
  instructorId: number;
  userId: number;
  firstName: string;
  lastName: string;
  phone: string;
  email: string;
  categories: string[];
  vehicle: string;
  active: boolean;
}

export interface Category {
  categoryId: number;
  categoryCode: string;
  categoryName: string;
}

export interface CandidateCategory {
  categoryId: number;
  categoryCode: string;
  enrollmentDate: string;
  status: TrainingStatus;
}

export interface Candidate {
  candidateId: number;
  instructorId: number;
  firstName: string;
  lastName: string;
  jmbg: string;
  dateOfBirth: string;
  address: string;
  phone: string;
  email: string;
  trainingStatus: TrainingStatus;
  totalPrice: number;
  createdAt: string;
  categories: CandidateCategory[];
  docNote?: string;
}

export interface Lesson {
  lessonId: number;
  candidateId: number;
  instructorId: number;
  categoryId: number;
  lessonDate: string; // ISO local datetime: YYYY-MM-DDTHH:mm:ss
  lessonType: LessonType;
  lessonStatus: LessonStatus;
  vehicle?: string;
  note?: string;
}

export interface Payment {
  paymentId: number;
  candidateId: number;
  amount: number;
  paymentDate: string; // YYYY-MM-DDTHH:mm:ss
  description: string;
}

export interface Exam {
  examId: number;
  candidateId: number;
  categoryId: number;
  examType: ExamType;
  examDate: string; // YYYY-MM-DDTHH:mm:ss
  result: ExamResult;
  score: number | null;
  attemptNumber?: number;
  notes?: string;
  location?: string;
}

export interface DocumentType {
  documentTypeId: number;
  documentName: string;
  requirementLabel: string;
}

export interface CandidateDocument {
  candidateDocumentId: number;
  candidateId: number;
  documentTypeId: number;
  status: DocumentStatus;
  submissionDate: string | null;
}

export interface Reminder {
  id: number;
  text: string;
  ownerUserId: number;
  createdAt: string;
}

export interface SchoolSettings {
  schoolName: string;
  address: string;
  phone: string;
  language: 'Bosanski' | 'English';
  emailNotifications: boolean;
  lessonReminders: boolean;
  examReminders: boolean;
}

export interface DriveDeskState {
  users: User[];
  instructors: Instructor[];
  categories: Category[];
  candidates: Candidate[];
  lessons: Lesson[];
  payments: Payment[];
  exams: Exam[];
  documentTypes: DocumentType[];
  candidateDocuments: CandidateDocument[];
  reminders: Reminder[];
  settings: SchoolSettings;
}
