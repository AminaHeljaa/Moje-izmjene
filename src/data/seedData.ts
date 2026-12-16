import {
  Candidate,
  CandidateDocument,
  Category,
  DocumentType,
  DriveDeskState,
  Exam,
  Instructor,
  Lesson,
  Payment,
  User,
} from '../types/models';

const users: User[] = [
  {
    userId: 1,
    username: 'admin',
    password: 'admin123',
    displayName: 'Marko Horvat',
    email: 'admin@drivedesk.ba',
    roleName: 'ADMIN',
    active: true,
    lastLogin: '2026-12-16T08:15:00',
  },
  {
    userId: 2,
    username: 'amila.cehajic',
    password: 'amila123',
    displayName: 'Amila Čehajić',
    email: 'amila.cehajic@drivedesk.demo',
    roleName: 'EMPLOYEE',
    active: true,
    lastLogin: '2026-12-16T07:50:00',
  },
  {
    userId: 3,
    username: 'demo.instruktor',
    password: 'demo123',
    displayName: 'Demo Instruktor',
    email: 'demo.instruktor@drivedesk.demo',
    roleName: 'EMPLOYEE',
    active: true,
    lastLogin: '2026-12-15T16:40:00',
  },
];

const categories: Category[] = [
  { categoryId: 1, categoryCode: 'A', categoryName: 'Motocikli' },
  { categoryId: 2, categoryCode: 'B', categoryName: 'Putnička vozila' },
  { categoryId: 3, categoryCode: 'C', categoryName: 'Teretna vozila' },
  { categoryId: 4, categoryCode: 'D', categoryName: 'Autobusi' },
];

const instructors: Instructor[] = [
  {
    instructorId: 1,
    userId: 2,
    firstName: 'Amila',
    lastName: 'Čehajić',
    phone: '061 111 111',
    email: 'amila.cehajic@drivedesk.demo',
    categories: ['A', 'B'],
    vehicle: 'VW Golf VII',
    active: true,
  },
  {
    instructorId: 2,
    userId: 3,
    firstName: 'Demo',
    lastName: 'Instruktor',
    phone: '061 222 222',
    email: 'demo.instruktor@drivedesk.demo',
    categories: ['B', 'C', 'D'],
    vehicle: 'Škoda Octavia / MAN',
    active: true,
  },
];

const candidates: Candidate[] = [
  {
    candidateId: 1,
    instructorId: 1,
    firstName: 'Emir',
    lastName: 'Hadžić',
    jmbg: '0000000000001',
    dateOfBirth: '2003-05-12',
    address: 'Kakanj',
    phone: '0600000001',
    email: 'emir.test@example.com',
    trainingStatus: 'ACTIVE',
    totalPrice: 1200,
    createdAt: '2026-11-01T09:00:00',
    categories: [{ categoryId: 2, categoryCode: 'B', enrollmentDate: '2026-11-01', status: 'ACTIVE' }],
  },
  {
    candidateId: 2,
    instructorId: 1,
    firstName: 'Lejla',
    lastName: 'Karić',
    jmbg: '0000000000002',
    dateOfBirth: '2004-08-21',
    address: 'Kakanj',
    phone: '0600000002',
    email: 'lejla.test@example.com',
    trainingStatus: 'ACTIVE',
    totalPrice: 1500,
    createdAt: '2026-11-05T10:00:00',
    categories: [
      { categoryId: 1, categoryCode: 'A', enrollmentDate: '2026-11-05', status: 'ACTIVE' },
      { categoryId: 2, categoryCode: 'B', enrollmentDate: '2026-11-05', status: 'ACTIVE' },
    ],
  },
  {
    candidateId: 3,
    instructorId: 2,
    firstName: 'Adnan',
    lastName: 'Kovač',
    jmbg: '0000000000003',
    dateOfBirth: '2002-11-03',
    address: 'Visoko',
    phone: '0600000003',
    email: 'adnan.test@example.com',
    trainingStatus: 'ACTIVE',
    totalPrice: 1800,
    createdAt: '2026-11-10T11:00:00',
    categories: [{ categoryId: 3, categoryCode: 'C', enrollmentDate: '2026-11-10', status: 'ACTIVE' }],
  },
  {
    candidateId: 4,
    instructorId: 1,
    firstName: 'Sara',
    lastName: 'Delić',
    jmbg: '0000000000004',
    dateOfBirth: '2004-02-14',
    address: 'Kakanj',
    phone: '0600000004',
    email: 'sara.test@example.com',
    trainingStatus: 'ACTIVE',
    totalPrice: 1400,
    createdAt: '2026-11-12T09:00:00',
    categories: [{ categoryId: 2, categoryCode: 'B', enrollmentDate: '2026-11-12', status: 'ACTIVE' }],
  },
  {
    candidateId: 5,
    instructorId: 1,
    firstName: 'Faruk',
    lastName: 'Bašić',
    jmbg: '0000000000005',
    dateOfBirth: '2003-09-11',
    address: 'Visoko',
    phone: '0600000005',
    email: 'faruk.test@example.com',
    trainingStatus: 'ACTIVE',
    totalPrice: 1500,
    createdAt: '2026-11-13T09:00:00',
    categories: [{ categoryId: 2, categoryCode: 'B', enrollmentDate: '2026-11-13', status: 'ACTIVE' }],
  },
  {
    candidateId: 6,
    instructorId: 1,
    firstName: 'Ajla',
    lastName: 'Hadžić',
    jmbg: '0000000000006',
    dateOfBirth: '2005-01-23',
    address: 'Kakanj',
    phone: '0600000006',
    email: 'ajla.test@example.com',
    trainingStatus: 'ACTIVE',
    totalPrice: 1350,
    createdAt: '2026-11-14T09:00:00',
    categories: [
      { categoryId: 1, categoryCode: 'A', enrollmentDate: '2026-11-14', status: 'ACTIVE' },
      { categoryId: 2, categoryCode: 'B', enrollmentDate: '2026-11-14', status: 'ACTIVE' },
    ],
  },
  {
    candidateId: 7,
    instructorId: 1,
    firstName: 'Hana',
    lastName: 'Omerović',
    jmbg: '0000000000007',
    dateOfBirth: '2002-06-08',
    address: 'Breza',
    phone: '0600000007',
    email: 'hana.test@example.com',
    trainingStatus: 'ACTIVE',
    totalPrice: 1600,
    createdAt: '2026-10-20T09:00:00',
    categories: [{ categoryId: 2, categoryCode: 'B', enrollmentDate: '2026-10-20', status: 'ACTIVE' }],
  },
  {
    candidateId: 8,
    instructorId: 1,
    firstName: 'Tarik',
    lastName: 'Begić',
    jmbg: '0000000000008',
    dateOfBirth: '2001-12-17',
    address: 'Kakanj',
    phone: '0600000008',
    email: 'tarik.test@example.com',
    trainingStatus: 'DROPPED',
    totalPrice: 1200,
    createdAt: '2026-10-22T09:00:00',
    categories: [{ categoryId: 3, categoryCode: 'C', enrollmentDate: '2026-10-22', status: 'DROPPED' }],
  },
  {
    candidateId: 9,
    instructorId: 1,
    firstName: 'Ena',
    lastName: 'Smajić',
    jmbg: '0000000000009',
    dateOfBirth: '2004-07-30',
    address: 'Visoko',
    phone: '0600000009',
    email: 'ena.test@example.com',
    trainingStatus: 'ACTIVE',
    totalPrice: 1450,
    createdAt: '2026-11-16T09:00:00',
    categories: [{ categoryId: 2, categoryCode: 'B', enrollmentDate: '2026-11-16', status: 'ACTIVE' }],
  },
  {
    candidateId: 10,
    instructorId: 2,
    firstName: 'Danis',
    lastName: 'Kapić',
    jmbg: '0000000000010',
    dateOfBirth: '2003-03-19',
    address: 'Kakanj',
    phone: '0600000010',
    email: 'danis.test@example.com',
    trainingStatus: 'ACTIVE',
    totalPrice: 1700,
    createdAt: '2026-11-17T09:00:00',
    categories: [
      { categoryId: 2, categoryCode: 'B', enrollmentDate: '2026-11-17', status: 'ACTIVE' },
      { categoryId: 4, categoryCode: 'D', enrollmentDate: '2026-11-19', status: 'ACTIVE' },
    ],
  },
  {
    candidateId: 11,
    instructorId: 2,
    firstName: 'Faris',
    lastName: 'Čengić',
    jmbg: '0000000000011',
    dateOfBirth: '2002-10-25',
    address: 'Visoko',
    phone: '0600000011',
    email: 'faris.test@example.com',
    trainingStatus: 'COMPLETED',
    totalPrice: 1800,
    createdAt: '2026-09-15T09:00:00',
    categories: [{ categoryId: 3, categoryCode: 'C', enrollmentDate: '2026-09-15', status: 'COMPLETED' }],
  },
  {
    candidateId: 12,
    instructorId: 2,
    firstName: 'Iva',
    lastName: 'Ramić',
    jmbg: '0000000000012',
    dateOfBirth: '2005-04-04',
    address: 'Breza',
    phone: '0600000012',
    email: 'iva.test@example.com',
    trainingStatus: 'ACTIVE',
    totalPrice: 1300,
    createdAt: '2026-11-18T09:00:00',
    categories: [{ categoryId: 1, categoryCode: 'A', enrollmentDate: '2026-11-18', status: 'ACTIVE' }],
  },
];

const lessons: Lesson[] = [
  { lessonId: 1, candidateId: 1, instructorId: 1, categoryId: 2, lessonDate: '2026-12-01T09:00:00', lessonType: 'THEORY', lessonStatus: 'COMPLETED', vehicle: 'Učionica 1' },
  { lessonId: 2, candidateId: 1, instructorId: 1, categoryId: 2, lessonDate: '2026-12-03T10:00:00', lessonType: 'PRACTICAL', lessonStatus: 'COMPLETED', vehicle: 'VW Golf VII' },
  { lessonId: 3, candidateId: 2, instructorId: 1, categoryId: 1, lessonDate: '2026-12-05T11:00:00', lessonType: 'THEORY', lessonStatus: 'COMPLETED', vehicle: 'Učionica 1' },
  { lessonId: 4, candidateId: 2, instructorId: 1, categoryId: 2, lessonDate: '2026-12-15T12:00:00', lessonType: 'PRACTICAL', lessonStatus: 'SCHEDULED', vehicle: 'VW Golf VII' },
  { lessonId: 5, candidateId: 3, instructorId: 2, categoryId: 3, lessonDate: '2026-12-08T14:00:00', lessonType: 'PRACTICAL', lessonStatus: 'CANCELLED', vehicle: 'MAN TGL' },
  { lessonId: 6, candidateId: 4, instructorId: 1, categoryId: 2, lessonDate: '2026-11-25T09:00:00', lessonType: 'THEORY', lessonStatus: 'COMPLETED', vehicle: 'Učionica 1' },
  { lessonId: 7, candidateId: 4, instructorId: 1, categoryId: 2, lessonDate: '2026-12-13T10:00:00', lessonType: 'PRACTICAL', lessonStatus: 'COMPLETED', vehicle: 'VW Golf VII' },
  { lessonId: 8, candidateId: 5, instructorId: 1, categoryId: 2, lessonDate: '2026-12-14T11:00:00', lessonType: 'PRACTICAL', lessonStatus: 'SCHEDULED', vehicle: 'VW Golf VII' },
  { lessonId: 9, candidateId: 6, instructorId: 1, categoryId: 1, lessonDate: '2026-11-27T09:00:00', lessonType: 'THEORY', lessonStatus: 'COMPLETED', vehicle: 'Učionica 1' },
  { lessonId: 10, candidateId: 6, instructorId: 1, categoryId: 2, lessonDate: '2026-12-04T10:00:00', lessonType: 'PRACTICAL', lessonStatus: 'COMPLETED', vehicle: 'VW Golf VII' },
  { lessonId: 11, candidateId: 7, instructorId: 1, categoryId: 2, lessonDate: '2026-11-28T11:00:00', lessonType: 'PRACTICAL', lessonStatus: 'COMPLETED', vehicle: 'VW Golf VII' },
  { lessonId: 12, candidateId: 7, instructorId: 1, categoryId: 2, lessonDate: '2026-12-18T12:00:00', lessonType: 'PRACTICAL', lessonStatus: 'SCHEDULED', vehicle: 'VW Golf VII' },
  { lessonId: 13, candidateId: 8, instructorId: 1, categoryId: 3, lessonDate: '2026-12-02T09:00:00', lessonType: 'THEORY', lessonStatus: 'COMPLETED', vehicle: 'Učionica 1' },
  { lessonId: 14, candidateId: 8, instructorId: 1, categoryId: 3, lessonDate: '2026-12-09T10:00:00', lessonType: 'PRACTICAL', lessonStatus: 'CANCELLED', vehicle: 'MAN TGL' },
  { lessonId: 15, candidateId: 9, instructorId: 1, categoryId: 2, lessonDate: '2026-12-06T09:00:00', lessonType: 'THEORY', lessonStatus: 'COMPLETED', vehicle: 'Učionica 1' },
  { lessonId: 16, candidateId: 9, instructorId: 1, categoryId: 2, lessonDate: '2026-12-16T10:00:00', lessonType: 'PRACTICAL', lessonStatus: 'SCHEDULED', vehicle: 'VW Golf VII' },
  { lessonId: 17, candidateId: 10, instructorId: 2, categoryId: 2, lessonDate: '2026-12-08T11:00:00', lessonType: 'THEORY', lessonStatus: 'COMPLETED', vehicle: 'Učionica 2' },
  { lessonId: 18, candidateId: 10, instructorId: 2, categoryId: 2, lessonDate: '2026-12-14T12:00:00', lessonType: 'PRACTICAL', lessonStatus: 'SCHEDULED', vehicle: 'Škoda Octavia' },
  { lessonId: 19, candidateId: 10, instructorId: 2, categoryId: 4, lessonDate: '2026-12-19T13:00:00', lessonType: 'PRACTICAL', lessonStatus: 'SCHEDULED', vehicle: 'Autobus Setra' },
  { lessonId: 20, candidateId: 11, instructorId: 2, categoryId: 3, lessonDate: '2026-12-10T09:00:00', lessonType: 'PRACTICAL', lessonStatus: 'CANCELLED', vehicle: 'MAN TGL' },
  { lessonId: 21, candidateId: 11, instructorId: 2, categoryId: 3, lessonDate: '2026-12-12T10:00:00', lessonType: 'PRACTICAL', lessonStatus: 'COMPLETED', vehicle: 'MAN TGL' },
  { lessonId: 22, candidateId: 12, instructorId: 2, categoryId: 1, lessonDate: '2026-12-11T11:00:00', lessonType: 'THEORY', lessonStatus: 'COMPLETED', vehicle: 'Učionica 2' },
  { lessonId: 23, candidateId: 12, instructorId: 2, categoryId: 1, lessonDate: '2026-12-17T12:00:00', lessonType: 'PRACTICAL', lessonStatus: 'SCHEDULED', vehicle: 'Yamaha MT-07' },
];

const payments: Payment[] = [
  { paymentId: 1, candidateId: 1, amount: 400, paymentDate: '2026-11-20T10:00:00', description: '[Gotovina] Prva rata' },
  { paymentId: 2, candidateId: 1, amount: 300, paymentDate: '2026-12-01T10:00:00', description: '[Žiralno] Druga rata' },
  { paymentId: 3, candidateId: 2, amount: 500, paymentDate: '2026-11-25T11:00:00', description: '[Kartica] Prva rata' },
  { paymentId: 4, candidateId: 2, amount: 250, paymentDate: '2026-12-05T11:00:00', description: '[Gotovina] Druga rata' },
  { paymentId: 5, candidateId: 3, amount: 600, paymentDate: '2026-12-08T12:00:00', description: '[Žiralno] Prva rata' },
  { paymentId: 6, candidateId: 4, amount: 400, paymentDate: '2026-11-20T10:00:00', description: '[Gotovina] Demo uplata 1 - rata 1' },
  { paymentId: 7, candidateId: 4, amount: 1000, paymentDate: '2026-12-02T10:00:00', description: '[Žiralno] Demo uplata 1 - rata 2' },
  { paymentId: 8, candidateId: 5, amount: 500, paymentDate: '2026-10-25T11:00:00', description: '[Gotovina] Demo uplata 2 - rata 1' },
  { paymentId: 9, candidateId: 5, amount: 350, paymentDate: '2026-12-05T11:00:00', description: '[Kartica] Demo uplata 2 - rata 2' },
  { paymentId: 10, candidateId: 6, amount: 600, paymentDate: '2026-11-02T12:00:00', description: '[Gotovina] Demo uplata 3 - rata 1' },
  { paymentId: 11, candidateId: 6, amount: 750, paymentDate: '2026-12-07T12:00:00', description: '[Žiralno] Demo uplata 3 - rata 2' },
  { paymentId: 12, candidateId: 7, amount: 800, paymentDate: '2026-10-18T09:00:00', description: '[Žiralno] Demo uplata 4 - rata 1' },
  { paymentId: 13, candidateId: 7, amount: 500, paymentDate: '2026-12-08T09:00:00', description: '[Gotovina] Demo uplata 4 - rata 2' },
  { paymentId: 14, candidateId: 8, amount: 300, paymentDate: '2026-11-04T10:00:00', description: '[Gotovina] Demo uplata 5 - rata 1' },
  { paymentId: 15, candidateId: 8, amount: 250, paymentDate: '2026-12-09T10:00:00', description: '[Gotovina] Demo uplata 5 - rata 2' },
  { paymentId: 16, candidateId: 9, amount: 700, paymentDate: '2026-11-06T11:00:00', description: '[Kartica] Demo uplata 6 - rata 1' },
  { paymentId: 17, candidateId: 9, amount: 500, paymentDate: '2026-12-10T11:00:00', description: '[Žiralno] Demo uplata 6 - rata 2' },
  { paymentId: 18, candidateId: 10, amount: 850, paymentDate: '2026-11-08T12:00:00', description: '[Žiralno] Demo uplata 7 - rata 1' },
  { paymentId: 19, candidateId: 10, amount: 400, paymentDate: '2026-12-11T12:00:00', description: '[Gotovina] Demo uplata 7 - rata 2' },
  { paymentId: 20, candidateId: 11, amount: 900, paymentDate: '2026-10-12T09:00:00', description: '[Žiralno] Demo uplata 8 - rata 1' },
  { paymentId: 21, candidateId: 11, amount: 900, paymentDate: '2026-11-12T09:00:00', description: '[Žiralno] Demo uplata 8 - rata 2' },
  { paymentId: 22, candidateId: 12, amount: 450, paymentDate: '2026-11-14T10:00:00', description: '[Kartica] Demo uplata 9 - rata 1' },
  { paymentId: 23, candidateId: 12, amount: 400, paymentDate: '2026-12-12T10:00:00', description: '[Gotovina] Demo uplata 9 - rata 2' },
];

const exams: Exam[] = [
  { examId: 1, candidateId: 1, categoryId: 2, examType: 'THEORY', examDate: '2026-12-02T09:00:00', result: 'PASSED', score: 90, location: 'Zenica — Ispitni centar' },
  { examId: 2, candidateId: 1, categoryId: 2, examType: 'PRACTICAL', examDate: '2026-12-06T10:00:00', result: 'FAILED', score: 52, location: 'Kakanj — Poligon' },
  { examId: 3, candidateId: 2, categoryId: 1, examType: 'THEORY', examDate: '2026-12-07T11:00:00', result: 'PASSED', score: 88, location: 'Zenica — Ispitni centar' },
  { examId: 4, candidateId: 3, categoryId: 3, examType: 'THEORY', examDate: '2026-12-09T09:00:00', result: 'FAILED', score: 45, location: 'Zenica — Ispitni centar' },
  { examId: 5, candidateId: 1, categoryId: 2, examType: 'PRACTICAL', examDate: '2026-11-28T09:00:00', result: 'PASSED', score: 84, location: 'Kakanj — Poligon' },
  { examId: 6, candidateId: 1, categoryId: 2, examType: 'THEORY', examDate: '2026-12-20T10:00:00', result: 'SCHEDULED', score: null, location: 'Zenica — Ispitni centar' },
  { examId: 7, candidateId: 2, categoryId: 2, examType: 'THEORY', examDate: '2026-11-30T09:00:00', result: 'FAILED', score: 48, location: 'Zenica — Ispitni centar' },
  { examId: 8, candidateId: 2, categoryId: 1, examType: 'PRACTICAL', examDate: '2026-12-21T10:00:00', result: 'SCHEDULED', score: null, location: 'Kakanj — Poligon' },
  { examId: 9, candidateId: 3, categoryId: 3, examType: 'PRACTICAL', examDate: '2026-12-03T11:00:00', result: 'PASSED', score: 91, location: 'Visoko — Poligon' },
  { examId: 10, candidateId: 3, categoryId: 3, examType: 'THEORY', examDate: '2026-12-22T09:00:00', result: 'SCHEDULED', score: null, location: 'Zenica — Ispitni centar' },
  { examId: 11, candidateId: 4, categoryId: 2, examType: 'THEORY', examDate: '2026-12-01T10:00:00', result: 'PASSED', score: 87, location: 'Zenica — Ispitni centar' },
  { examId: 12, candidateId: 4, categoryId: 2, examType: 'PRACTICAL', examDate: '2026-12-23T11:00:00', result: 'SCHEDULED', score: null, location: 'Kakanj — Poligon' },
  { examId: 13, candidateId: 5, categoryId: 2, examType: 'THEORY', examDate: '2026-12-02T09:00:00', result: 'FAILED', score: 52, location: 'Zenica — Ispitni centar' },
  { examId: 14, candidateId: 5, categoryId: 2, examType: 'PRACTICAL', examDate: '2026-12-24T10:00:00', result: 'SCHEDULED', score: null, location: 'Kakanj — Poligon' },
  { examId: 15, candidateId: 6, categoryId: 1, examType: 'THEORY', examDate: '2026-12-03T10:00:00', result: 'PASSED', score: 78, location: 'Zenica — Ispitni centar' },
  { examId: 16, candidateId: 6, categoryId: 1, examType: 'PRACTICAL', examDate: '2026-12-26T09:00:00', result: 'SCHEDULED', score: null, location: 'Kakanj — Poligon' },
  { examId: 17, candidateId: 7, categoryId: 2, examType: 'THEORY', examDate: '2026-11-29T11:00:00', result: 'FAILED', score: 43, location: 'Zenica — Ispitni centar' },
  { examId: 18, candidateId: 7, categoryId: 2, examType: 'PRACTICAL', examDate: '2026-12-27T10:00:00', result: 'SCHEDULED', score: null, location: 'Kakanj — Poligon' },
  { examId: 19, candidateId: 8, categoryId: 3, examType: 'THEORY', examDate: '2026-12-04T09:00:00', result: 'PASSED', score: 82, location: 'Zenica — Ispitni centar' },
  { examId: 20, candidateId: 8, categoryId: 3, examType: 'PRACTICAL', examDate: '2026-12-11T11:00:00', result: 'FAILED', score: 39, location: 'Visoko — Poligon' },
  { examId: 21, candidateId: 9, categoryId: 2, examType: 'THEORY', examDate: '2026-12-05T10:00:00', result: 'PASSED', score: 89, location: 'Zenica — Ispitni centar' },
  { examId: 22, candidateId: 9, categoryId: 2, examType: 'PRACTICAL', examDate: '2026-12-29T09:00:00', result: 'SCHEDULED', score: null, location: 'Kakanj — Poligon' },
  { examId: 23, candidateId: 10, categoryId: 2, examType: 'THEORY', examDate: '2026-12-06T11:00:00', result: 'FAILED', score: 55, location: 'Zenica — Ispitni centar' },
  { examId: 24, candidateId: 10, categoryId: 2, examType: 'PRACTICAL', examDate: '2026-12-30T10:00:00', result: 'SCHEDULED', score: null, location: 'Kakanj — Poligon' },
  { examId: 25, candidateId: 10, categoryId: 4, examType: 'PRACTICAL', examDate: '2026-12-28T11:00:00', result: 'SCHEDULED', score: null, location: 'Zenica — Ispitni centar' },
  { examId: 26, candidateId: 11, categoryId: 3, examType: 'THEORY', examDate: '2026-12-07T09:00:00', result: 'PASSED', score: 94, location: 'Zenica — Ispitni centar' },
  { examId: 27, candidateId: 12, categoryId: 1, examType: 'THEORY', examDate: '2026-12-31T10:00:00', result: 'SCHEDULED', score: null, location: 'Zenica — Ispitni centar' },
];

const documentTypes: DocumentType[] = [
  { documentTypeId: 1, documentName: 'Ljekarsko uvjerenje', requirementLabel: 'Obavezno' },
  { documentTypeId: 2, documentName: 'Lična karta', requirementLabel: 'Obavezno' },
  { documentTypeId: 3, documentName: 'Ugovor o obuci', requirementLabel: 'Obavezno' },
  { documentTypeId: 4, documentName: 'Prijava za polaganje ispita', requirementLabel: 'Obavezno' },
  { documentTypeId: 5, documentName: 'Potvrda o završenoj obuci', requirementLabel: 'Po završetku obuke' },
];

function buildSeedDocuments(): CandidateDocument[] {
  const docs: CandidateDocument[] = [];
  let docId = 1;
  for (const c of candidates) {
    const lastDigit = Number(c.jmbg.slice(-1));
    for (const dt of documentTypes) {
      let status: 'SUBMITTED' | 'MISSING' = (lastDigit + dt.documentTypeId) % 3 === 0 ? 'MISSING' : 'SUBMITTED';
      let submissionDate: string | null =
        status === 'SUBMITTED'
          ? `2026-11-${String(15 + lastDigit).padStart(2, '0')}`
          : null;

      // Apply overrides from 09_seed_candidate_documents.sql & 12_test_data
      if (c.candidateId === 1 && dt.documentTypeId <= 2) {
        status = 'SUBMITTED';
        submissionDate = '2026-11-20';
      } else if (c.candidateId === 1 && dt.documentTypeId === 3) {
        status = 'MISSING';
        submissionDate = null;
      } else if (c.candidateId === 2 && dt.documentTypeId === 1) {
        status = 'SUBMITTED';
        submissionDate = '2026-11-25';
      } else if (c.candidateId === 2 && dt.documentTypeId === 2) {
        status = 'MISSING';
        submissionDate = null;
      } else if (c.candidateId === 3 && dt.documentTypeId === 1) {
        status = 'SUBMITTED';
        submissionDate = '2026-12-01';
      } else if (c.candidateId === 11) {
        status = 'SUBMITTED';
        submissionDate = '2026-12-10';
      }

      docs.push({
        candidateDocumentId: docId++,
        candidateId: c.candidateId,
        documentTypeId: dt.documentTypeId,
        status,
        submissionDate,
      });
    }
  }
  return docs;
}

export function createInitialSeedState(): DriveDeskState {
  return {
    users: structuredClone(users),
    instructors: structuredClone(instructors),
    categories: structuredClone(categories),
    candidates: structuredClone(candidates),
    lessons: structuredClone(lessons),
    payments: structuredClone(payments),
    exams: structuredClone(exams),
    documentTypes: structuredClone(documentTypes),
    candidateDocuments: buildSeedDocuments(),
    reminders: [
      {
        id: 1,
        text: 'Provjeriti ljekarsko uvjerenje za Emira Hadžića',
        ownerUserId: 1,
        createdAt: '2026-12-16T08:00:00',
      },
      {
        id: 2,
        text: 'Pripremiti raspored polaganja za 20.12.',
        ownerUserId: 2,
        createdAt: '2026-12-16T08:10:00',
      },
    ],
    settings: {
      schoolName: 'Autoškola INSTRUKTORICA AMILA',
      address: 'Kakanj, Bosna i Hercegovina',
      phone: '061 111 111',
      language: 'Bosanski',
      emailNotifications: true,
      lessonReminders: true,
      examReminders: true,
    },
  };
}
