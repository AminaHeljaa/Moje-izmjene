import { Candidate } from '../types/models';

export function parsePaymentAmount(amountText: string): number {
  const normalized = (amountText ?? '').trim().replace(',', '.');
  if (!/^\d+(\.\d{1,2})?$/.test(normalized)) {
    throw new Error('Invalid payment amount');
  }
  const parsed = Number(normalized);
  if (!Number.isFinite(parsed)) {
    throw new Error('Invalid payment amount');
  }
  return Math.round(parsed * 100) / 100;
}

export function validatePayment(
  candidate: Candidate | null | undefined,
  amountText: string,
  dateStr: string,
  description: string
): string | null {
  if (!candidate) {
    return 'Odaberite kandidata.';
  }
  let amount: number;
  try {
    amount = parsePaymentAmount(amountText);
  } catch {
    return 'Unesite ispravan iznos, npr. 250,00.';
  }
  const intDigits = Math.floor(amount).toString().length;
  if (amount <= 0 || intDigits > 8) {
    return 'Iznos mora biti veći od nule i najviše 8 cifara prije decimale.';
  }
  if (!dateStr) {
    return 'Odaberite datum uplate.';
  }
  const today = new Date().toISOString().slice(0, 10);
  if (dateStr > today) {
    return 'Datum uplate ne može biti u budućnosti.';
  }
  if (description && description.trim().length > 255) {
    return 'Opis može sadržavati najviše 255 znakova.';
  }
  return null;
}

export function sanitizeCurrencyInput(input: string): string {
  if (!input) return '';
  let out = '';
  let hasSeparator = false;
  let decimals = 0;
  let integers = 0;
  for (const ch of input) {
    if (ch >= '0' && ch <= '9') {
      if (hasSeparator) {
        if (decimals < 2) {
          out += ch;
          decimals++;
        }
      } else if (integers < 8) {
        out += ch;
        integers++;
      }
    } else if ((ch === ',' || ch === '.') && !hasSeparator) {
      if (out.length === 0) {
        out += '0';
        integers = 1;
      }
      out += ',';
      hasSeparator = true;
    }
  }
  return out;
}
