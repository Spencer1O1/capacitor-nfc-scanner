import { registerPlugin } from '@capacitor/core';

import type { NfcScannerPlugin } from './definitions';

const NfcScanner = registerPlugin<NfcScannerPlugin>('NfcScanner', {
  web: () => import('./web').then((m) => new m.NfcScannerWeb()),
});

export * from './definitions';
export { NfcScanner };
