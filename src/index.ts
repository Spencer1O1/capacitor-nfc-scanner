import { registerPlugin } from '@capacitor/core';
import type { NfcScannerPlugin } from './definitions';

export * from './definitions';
export const NfcScanner = registerPlugin<NfcScannerPlugin>('NfcScanner');
