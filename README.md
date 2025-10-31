# nfc-tools

A plugin to scan, read, and write to NFC tags with NDEF data

## Install

```bash
npm install capacitor-nfc-tools
npx cap sync
```

## IOS Permissions

In Xcode:

1. Open your plugin's
2. Select the plugin target.
3. Go to Signing & Capabilities.
4. Click + Capability -> Add Near Field Communicationn Tag Reading.

## API

<docgen-index>

* [`startScan()`](#startscan)
* [`stopScan()`](#stopscan)
* [`addListener('onTagScanned', ...)`](#addlistenerontagscanned-)
* [Interfaces](#interfaces)

</docgen-index>

<docgen-api>
<!--Update the source file JSDoc comments and rerun docgen to update the docs below-->

### startScan()

```typescript
startScan() => Promise<void>
```

--------------------


### stopScan()

```typescript
stopScan() => Promise<void>
```

--------------------


### addListener('onTagScanned', ...)

```typescript
addListener(eventName: 'onTagScanned', listenerFunc: (info: NfcTagInfo) => void) => Promise<{ remove: () => void; }>
```

| Param              | Type                                                                 |
| ------------------ | -------------------------------------------------------------------- |
| **`eventName`**    | <code>'onTagScanned'</code>                                          |
| **`listenerFunc`** | <code>(info: <a href="#nfctaginfo">NfcTagInfo</a>) =&gt; void</code> |

**Returns:** <code>Promise&lt;{ remove: () =&gt; void; }&gt;</code>

--------------------


### Interfaces


#### NfcTagInfo

| Prop              | Type                                                          |
| ----------------- | ------------------------------------------------------------- |
| **`id`**          | <code>string</code>                                           |
| **`ndefRecords`** | <code>{ type: string; id: string; payload: string; }[]</code> |

</docgen-api>
