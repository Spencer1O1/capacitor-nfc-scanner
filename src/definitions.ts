export interface NfcTagInfo {
  id?: string;
  ndefRecords?: {
    type: string;
    id: string;
    payload: string;
  }[];
}

export interface NfcScannerPlugin {
  startScan(): Promise<void>;
  stopScan(): Promise<void>;
  addListener(eventName: 'onTagScanned', listenerFunc: (info: NfcTagInfo) => void): Promise<{ remove: () => void }>;
  // echo(options: { value: string }): Promise<{ value: string }>;
}
