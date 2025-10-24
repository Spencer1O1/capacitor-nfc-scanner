export interface NfcScannerPlugin {
  echo(options: { value: string }): Promise<{ value: string }>;
}
