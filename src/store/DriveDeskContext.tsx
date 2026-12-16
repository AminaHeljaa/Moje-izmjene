import React, { createContext, useContext, useEffect, useMemo, useState } from 'react';
import {
  Candidate,
  CandidateDocument,
  DriveDeskState,
  Exam,
  Instructor,
  Lesson,
  Payment,
  SchoolSettings,
  User,
} from '../types/models';
import { createInitialSeedState } from '../data/seedData';

const STORAGE_KEY = 'drivedesk_state_v1';
const SESSION_KEY = 'drivedesk_session_user_id';

interface DriveDeskContextValue {
  state: DriveDeskState;
  currentUser: User | null;
  currentInstructor: Instructor | null;
  login: (usernameOrEmail: string, password: string, remember: boolean) => { ok: boolean; error?: string; user?: User };
  logout: () => void;
  addReminder: (text: string) => void;
  deleteReminder: (id: number) => void;
  // Candidates
  addCandidate: (data: Omit<Candidate, 'candidateId' | 'createdAt'>) => Candidate;
  updateCandidate: (candidate: Candidate) => void;
  deleteCandidate: (candidateId: number) => void;
  // Instructors
  addInstructor: (data: Omit<Instructor, 'instructorId' | 'userId'> & { username?: string }) => void;
  updateInstructor: (instructor: Instructor) => void;
  deleteInstructor: (instructorId: number) => void;
  // Lessons
  addLesson: (data: Omit<Lesson, 'lessonId'>) => Lesson;
  updateLesson: (lesson: Lesson) => void;
  deleteLesson: (lessonId: number) => void;
  // Payments
  addPayment: (data: Omit<Payment, 'paymentId'>) => Payment;
  updatePayment: (payment: Payment) => void;
  deletePayment: (paymentId: number) => boolean;
  // Exams
  addExam: (data: Omit<Exam, 'examId'>) => Exam;
  updateExam: (exam: Exam) => void;
  deleteExam: (examId: number) => void;
  // Documents
  saveCandidateDocuments: (candidateId: number, updates: Pick<CandidateDocument, 'documentTypeId' | 'status' | 'submissionDate'>[], note?: string) => void;
  // Users
  addUser: (data: Omit<User, 'userId' | 'lastLogin'>) => User;
  updateUser: (user: User) => void;
  deleteUser: (userId: number) => void;
  // Settings & backup
  updateSettings: (settings: Partial<SchoolSettings>) => void;
  updateCurrentUserProfile: (displayName: string, username: string, email: string) => void;
  changeCurrentUserPassword: (newPassword: string) => void;
  restoreBackup: (json: DriveDeskState) => void;
  resetToSeed: () => void;
}

const DriveDeskContext = createContext<DriveDeskContextValue | null>(null);

function loadInitialState(): DriveDeskState {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw) as DriveDeskState;
      if (parsed && Array.isArray(parsed.users) && Array.isArray(parsed.candidates)) {
        return parsed;
      }
    }
  } catch {
    // fallback to seed
  }
  return createInitialSeedState();
}

export const DriveDeskProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [state, setState] = useState<DriveDeskState>(loadInitialState);
  const [currentUserId, setCurrentUserId] = useState<number | null>(() => {
    try {
      const saved = localStorage.getItem(SESSION_KEY) ?? sessionStorage.getItem(SESSION_KEY);
      return saved ? Number(saved) : null;
    } catch {
      return null;
    }
  });

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch {
      // ignore quota errors
    }
  }, [state]);

  const currentUser = useMemo(
    () => state.users.find((u) => u.userId === currentUserId) ?? null,
    [state.users, currentUserId]
  );

  const currentInstructor = useMemo(
    () => (currentUser ? state.instructors.find((i) => i.userId === currentUser.userId) ?? null : null),
    [state.instructors, currentUser]
  );

  const login: DriveDeskContextValue['login'] = (usernameOrEmail, password, remember) => {
    const trimmed = usernameOrEmail.trim().toLowerCase();
    if (!trimmed || !password) {
      return { ok: false, error: 'Molimo unesite korisničko ime i lozinku.' };
    }
    const found = state.users.find(
      (u) => u.username.toLowerCase() === trimmed || u.email.toLowerCase() === trimmed
    );
    if (!found || !found.active || found.password !== password) {
      return {
        ok: false,
        error: 'Korisničko ime ili lozinka nisu ispravni, ili je korisnički račun deaktiviran.',
      };
    }

    const now = new Date().toISOString().slice(0, 19);
    setState((prev) => ({
      ...prev,
      users: prev.users.map((u) => (u.userId === found.userId ? { ...u, lastLogin: now } : u)),
    }));
    setCurrentUserId(found.userId);

    try {
      if (remember) {
        localStorage.setItem(SESSION_KEY, String(found.userId));
      } else {
        localStorage.removeItem(SESSION_KEY);
        sessionStorage.setItem(SESSION_KEY, String(found.userId));
      }
    } catch {
      // ignore storage errors
    }

    return { ok: true, user: found };
  };

  const logout = () => {
    setCurrentUserId(null);
    try {
      localStorage.removeItem(SESSION_KEY);
      sessionStorage.removeItem(SESSION_KEY);
    } catch {
      // ignore
    }
  };

  const addReminder = (text: string) => {
    const trimmed = text.trim();
    if (!trimmed || !currentUser) return;
    setState((prev) => ({
      ...prev,
      reminders: [
        {
          id: Math.max(0, ...prev.reminders.map((r) => r.id)) + 1,
          text: trimmed,
          ownerUserId: currentUser.userId,
          createdAt: new Date().toISOString(),
        },
        ...prev.reminders,
      ],
    }));
  };

  const deleteReminder = (id: number) => {
    setState((prev) => ({
      ...prev,
      reminders: prev.reminders.filter((r) => r.id !== id),
    }));
  };

  const addCandidate: DriveDeskContextValue['addCandidate'] = (data) => {
    const nextId = Math.max(0, ...state.candidates.map((c) => c.candidateId)) + 1;
    const newCandidate: Candidate = {
      ...data,
      candidateId: nextId,
      createdAt: new Date().toISOString().slice(0, 19),
    };
    const nextDocIdStart = Math.max(0, ...state.candidateDocuments.map((d) => d.candidateDocumentId)) + 1;
    const initialDocs: CandidateDocument[] = state.documentTypes.map((dt, idx) => ({
      candidateDocumentId: nextDocIdStart + idx,
      candidateId: nextId,
      documentTypeId: dt.documentTypeId,
      status: 'MISSING',
      submissionDate: null,
    }));

    setState((prev) => ({
      ...prev,
      candidates: [newCandidate, ...prev.candidates],
      candidateDocuments: [...prev.candidateDocuments, ...initialDocs],
    }));
    return newCandidate;
  };

  const updateCandidate = (candidate: Candidate) => {
    setState((prev) => ({
      ...prev,
      candidates: prev.candidates.map((c) => (c.candidateId === candidate.candidateId ? candidate : c)),
    }));
  };

  const deleteCandidate = (candidateId: number) => {
    setState((prev) => ({
      ...prev,
      candidates: prev.candidates.filter((c) => c.candidateId !== candidateId),
      lessons: prev.lessons.filter((l) => l.candidateId !== candidateId),
      payments: prev.payments.filter((p) => p.candidateId !== candidateId),
      exams: prev.exams.filter((e) => e.candidateId !== candidateId),
      candidateDocuments: prev.candidateDocuments.filter((d) => d.candidateId !== candidateId),
    }));
  };

  const addInstructor: DriveDeskContextValue['addInstructor'] = (data) => {
    setState((prev) => {
      const nextUserId = Math.max(0, ...prev.users.map((u) => u.userId)) + 1;
      const nextInstId = Math.max(0, ...prev.instructors.map((i) => i.instructorId)) + 1;
      const username =
        data.username?.trim() ||
        `${data.firstName.toLowerCase()}.${data.lastName.toLowerCase()}`.replace(/[^a-z.]/g, '');
      const newUser: User = {
        userId: nextUserId,
        username,
        password: 'password123',
        displayName: `${data.firstName} ${data.lastName}`,
        email: data.email,
        roleName: 'EMPLOYEE',
        active: data.active,
        lastLogin: new Date().toISOString().slice(0, 19),
      };
      const newInst: Instructor = {
        instructorId: nextInstId,
        userId: nextUserId,
        firstName: data.firstName,
        lastName: data.lastName,
        phone: data.phone,
        email: data.email,
        categories: data.categories,
        vehicle: data.vehicle,
        active: data.active,
      };
      return {
        ...prev,
        users: [...prev.users, newUser],
        instructors: [...prev.instructors, newInst],
      };
    });
  };

  const updateInstructor = (instructor: Instructor) => {
    setState((prev) => ({
      ...prev,
      instructors: prev.instructors.map((i) =>
        i.instructorId === instructor.instructorId ? instructor : i
      ),
      users: prev.users.map((u) =>
        u.userId === instructor.userId
          ? { ...u, displayName: `${instructor.firstName} ${instructor.lastName}`, email: instructor.email, active: instructor.active }
          : u
      ),
    }));
  };

  const deleteInstructor = (instructorId: number) => {
    setState((prev) => ({
      ...prev,
      instructors: prev.instructors.filter((i) => i.instructorId !== instructorId),
    }));
  };

  const addLesson: DriveDeskContextValue['addLesson'] = (data) => {
    const nextId = Math.max(0, ...state.lessons.map((l) => l.lessonId)) + 1;
    const lesson: Lesson = { ...data, lessonId: nextId };
    setState((prev) => ({
      ...prev,
      lessons: [lesson, ...prev.lessons],
    }));
    return lesson;
  };

  const updateLesson = (lesson: Lesson) => {
    setState((prev) => ({
      ...prev,
      lessons: prev.lessons.map((l) => (l.lessonId === lesson.lessonId ? lesson : l)),
    }));
  };

  const deleteLesson = (lessonId: number) => {
    setState((prev) => ({
      ...prev,
      lessons: prev.lessons.filter((l) => l.lessonId !== lessonId),
    }));
  };

  const addPayment: DriveDeskContextValue['addPayment'] = (data) => {
    const nextId = Math.max(0, ...state.payments.map((p) => p.paymentId)) + 1;
    const payment: Payment = { ...data, paymentId: nextId };
    setState((prev) => ({
      ...prev,
      payments: [payment, ...prev.payments],
    }));
    return payment;
  };

  const updatePayment = (payment: Payment) => {
    setState((prev) => ({
      ...prev,
      payments: prev.payments.map((p) => (p.paymentId === payment.paymentId ? payment : p)),
    }));
  };

  const deletePayment = (paymentId: number) => {
    const exists = state.payments.some((p) => p.paymentId === paymentId);
    if (!exists) return false;
    setState((prev) => ({
      ...prev,
      payments: prev.payments.filter((p) => p.paymentId !== paymentId),
    }));
    return true;
  };

  const addExam: DriveDeskContextValue['addExam'] = (data) => {
    const nextId = Math.max(0, ...state.exams.map((e) => e.examId)) + 1;
    const exam: Exam = { ...data, examId: nextId };
    setState((prev) => ({
      ...prev,
      exams: [exam, ...prev.exams],
    }));
    return exam;
  };

  const updateExam = (exam: Exam) => {
    setState((prev) => ({
      ...prev,
      exams: prev.exams.map((e) => (e.examId === exam.examId ? exam : e)),
    }));
  };

  const deleteExam = (examId: number) => {
    setState((prev) => ({
      ...prev,
      exams: prev.exams.filter((e) => e.examId !== examId),
    }));
  };

  const saveCandidateDocuments: DriveDeskContextValue['saveCandidateDocuments'] = (
    candidateId,
    updates,
    note
  ) => {
    setState((prev) => {
      let nextDocId = Math.max(0, ...prev.candidateDocuments.map((d) => d.candidateDocumentId)) + 1;
      const otherDocs = prev.candidateDocuments.filter((d) => d.candidateId !== candidateId);
      const existingForCandidate = prev.candidateDocuments.filter((d) => d.candidateId === candidateId);

      const mergedForCandidate: CandidateDocument[] = updates.map((u) => {
        const match = existingForCandidate.find((d) => d.documentTypeId === u.documentTypeId);
        return {
          candidateDocumentId: match ? match.candidateDocumentId : nextDocId++,
          candidateId,
          documentTypeId: u.documentTypeId,
          status: u.status,
          submissionDate: u.submissionDate,
        };
      });

      return {
        ...prev,
        candidateDocuments: [...otherDocs, ...mergedForCandidate],
        candidates: prev.candidates.map((c) =>
          c.candidateId === candidateId ? { ...c, docNote: note ?? c.docNote } : c
        ),
      };
    });
  };

  const addUser: DriveDeskContextValue['addUser'] = (data) => {
    const nextId = Math.max(0, ...state.users.map((u) => u.userId)) + 1;
    const user: User = {
      ...data,
      userId: nextId,
      lastLogin: 'Nikad',
    };
    setState((prev) => ({
      ...prev,
      users: [...prev.users, user],
    }));
    return user;
  };

  const updateUser = (user: User) => {
    setState((prev) => ({
      ...prev,
      users: prev.users.map((u) => (u.userId === user.userId ? user : u)),
    }));
  };

  const deleteUser = (userId: number) => {
    setState((prev) => ({
      ...prev,
      users: prev.users.filter((u) => u.userId !== userId),
    }));
  };

  const updateSettings = (partial: Partial<SchoolSettings>) => {
    setState((prev) => ({
      ...prev,
      settings: { ...prev.settings, ...partial },
    }));
  };

  const updateCurrentUserProfile = (displayName: string, username: string, email: string) => {
    if (!currentUser) return;
    setState((prev) => ({
      ...prev,
      users: prev.users.map((u) =>
        u.userId === currentUser.userId ? { ...u, displayName, username, email } : u
      ),
    }));
  };

  const changeCurrentUserPassword = (newPassword: string) => {
    if (!currentUser) return;
    setState((prev) => ({
      ...prev,
      users: prev.users.map((u) =>
        u.userId === currentUser.userId ? { ...u, password: newPassword } : u
      ),
    }));
  };

  const restoreBackup = (json: DriveDeskState) => {
    setState(json);
  };

  const resetToSeed = () => {
    setState(createInitialSeedState());
  };

  return (
    <DriveDeskContext.Provider
      value={{
        state,
        currentUser,
        currentInstructor,
        login,
        logout,
        addReminder,
        deleteReminder,
        addCandidate,
        updateCandidate,
        deleteCandidate,
        addInstructor,
        updateInstructor,
        deleteInstructor,
        addLesson,
        updateLesson,
        deleteLesson,
        addPayment,
        updatePayment,
        deletePayment,
        addExam,
        updateExam,
        deleteExam,
        saveCandidateDocuments,
        addUser,
        updateUser,
        deleteUser,
        updateSettings,
        updateCurrentUserProfile,
        changeCurrentUserPassword,
        restoreBackup,
        resetToSeed,
      }}
    >
      {children}
    </DriveDeskContext.Provider>
  );
};

export function useDriveDesk(): DriveDeskContextValue {
  const ctx = useContext(DriveDeskContext);
  if (!ctx) {
    throw new Error('useDriveDesk must be used inside DriveDeskProvider');
  }
  return ctx;
}
