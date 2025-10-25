import Foundation
import Capacitor
import CoreNFC

/**
 * Please read the Capacitor iOS Plugin Development Guide
 * here: https://capacitorjs.com/docs/plugins/ios
 */
@objc(NfcScannerPlugin)
public class NfcScannerPlugin: CAPPlugin, NFCNDEFReaderSessionDelegate {
    private var nfcSession: NFCNDEFReaderSession?
    private var isScanning = false

    @objc func startScan(_ call: CAPPluginCall) {
        guard NFCNDEFReaderSession.readingAvailable else {
            call.reject("NFC is not available on this device")
            return
        }

        isScanning = true
        nfcSession = NFCNDEFReaderSession(delegate: self, queue: nil, invalidateAfterFirstRead: true)
        nfcSession?.alertMessage = "Hold your iPhone near the NFC tag."
        nfcSession?.begin()
        call.resolve()
    }

    @objc func stopScan(_ call: CAPPluginCall) {
        isScanning = false
        nfcSession?.invalidate()
        nfcSession = nil
        call.resolve()
    }

    // MARK: - NFCNDEFReaderSessionDelegate

    public func readerSessison(_ session: NFCNDEFReaderSession, didInvalidateWithError error: Error) {
        isScanning = false
    }

    public func readerSession(_ session: NFCNDEFReaderSession, didDetectNDEFs messages: [NFCNDEFMessage]) {
        guard isScanning else { return }

        var tagRecords: [[String: Any]] = []

        for message in messages {
            for record in message.records {
                let type = String(data: record.type, encoding: .utf8) ?? "unknown"
                let id = String(data: record.identifier, encoding: .utf8) ?? ""
                let payload = String(data: record.payload, encoding: .utf8) ?? ""

                tagRecords.append([
                    "type": type,
                    "id": id,
                    "payload": payload
                ])
            }
        }

        let result: [String: Any] = [
            "ndefRecords": tagRecords
        ]
        notifyListeners("onTagScanned", data: result)
        isScanning = false
    }

    // public let identifier = "NfcScannerPlugin"
    // public let jsName = "NfcScanner"
    // public let pluginMethods: [CAPPluginMethod] = [
    //     CAPPluginMethod(name: "echo", returnType: CAPPluginReturnPromise)
    // ]
    // private let implementation = NfcScanner()

    // @objc func echo(_ call: CAPPluginCall) {
    //     let value = call.getString("value") ?? ""
    //     call.resolve([
    //         "value": implementation.echo(value)
    //     ])
    // }
}
