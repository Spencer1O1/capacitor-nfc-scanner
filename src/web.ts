import { WebPlugin } from '@capacitor/core';

import type { NfcScannerPlugin } from './definitions';

export class NfcScannerWeb extends WebPlugin implements NfcScannerPlugin {
  async echo(options: { value: string }): Promise<{ value: string }> {
    console.log('ECHO', options);
    return options;
  }
}
