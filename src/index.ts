import { registerPlugin } from '@capacitor/core';
import type { NfcToolsPlugin } from './definitions';

export * from './definitions';
export const NfcTools = registerPlugin<NfcToolsPlugin>('NfcTools');
