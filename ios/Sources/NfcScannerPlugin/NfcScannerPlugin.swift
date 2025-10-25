import Foundation
import Capacitor
import CoreNFC

/**
 * Please read the Capacitor iOS Plugin Development Guide
 * here: https://capacitorjs.com/docs/plugins/ios
 */
@objc(NfcScannerPlugin)
public class NfcScannerPlugin: CAPPlugin, NFCTagReaderSessionDelegate {
    private var tagSession: NFCTagReaderSession?
    private var isScanning = false

    @objc func startScan(_ call: CAPPluginCall) {
        guard NFCNDEFReaderSession.readingAvailable else {
            call.reject("NFC is not available on this device")
            return
        }

        isScanning = true
        nfcSession = NFCTagReaderSession(pollingOption: .iso14443, delegate: self, queue: nil)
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

    public func tagReaderSession(_ session: NFCTagReaderSession, didInvalidateWithError error: Error) {
        isScanning = false
    }

    public func tagReaderSession(_ session: NFCTagReaderSession, didDetect tags: [NFCTag]) {
        guard isScanning, let firstTag = tags.first else { return }

        session.connect(to: firstTag) { error in
            if let error = error {
                session.invalidate(errorMessage: "Connection failed: \(error.localizedDescription)")
                self.isScanning = false
                return
            }

            var tagId: String?

            switch firstTag {
            case .miFare(let miFareTag):
                tagId = miFareTag.identifier.map { String(format: "%02X", $0) }.joined()
            case .iso7816(let isoTag):
                tagId = isoTag.identifier.map { String(format: "%02X", $0) }.joined()
            case .iso15693(let isoTag):
                tagId = isoTag.identifier.map { String(format: "%02X", $0) }.joined()
            case .feliCa(let felicaTag):
                tagId = felicaTag.currentIDm.map { String(format: "%02X", $0) }.joined()
            @unknown default:
                session.invalidate(errorMessage: "Unsupported tag type")
                self.isScanning = false
                return
            }

            // Try to read NDEF records if supported
            if case let .miFare(tag) = firstTag, let ndefTag = tag as? NFCNDEFTag {
                ndefTag.queryNDEFStatus { status, capacity, error in
                    guard error == nil, status == .readOnly || status == .readWrite else {
                        self.sendTagResult(session: session, tagId: tagId, records: [])
                        return
                    }

                    ndefTag.readNDEF { message, error in
                        var records: [[String: Any]] = []

                        if let message = message {
                            for record in message.records {
                                let type = String(data: record.type, encoding: .utf8) ?? ""
                                let id = String(data: record.identifier, encoding: .utf8) ?? ""
                                let payload = String(data: record.payload, encoding: .utf8) ?? ""

                                records.append([
                                    "type": type,
                                    "id": id,
                                    "payload": payload
                                ])
                            }
                        }

                        self.sendTagResult(session: session, tagId: tagId, records: records)
                    }
                }
            } else {
                self.sendTagResult(session: session, tagId: tagId, records: [])
            }
        }
    }

    private func sendTagResult(session: NFCTagReaderSession, tagId: String?, records: [[String: Any]]) {
        var result: [String: Any] = [:]
        if let tagId = tagId {
            result["id"] = tagId
        }
        result["ndefRecords"] = records
        notifyListeners("onTagScanned", data: result)
        session.invalidate()
        isScanning = false
    }
}
