import React, { useEffect, useRef, useState } from 'react'
import { Html5Qrcode } from 'html5-qrcode'

/**
 * Browser-camera QR scanner. Emits the decoded text via onScan exactly once
 * per detected code (debounced) so the same QR isn't submitted repeatedly.
 */
export default function QrScanner({ onScan, active }) {
  const containerId = 'qr-reader-region'
  const scannerRef = useRef(null)
  const lastScanRef = useRef({ text: null, time: 0 })
  const [status, setStatus] = useState('idle') // idle | starting | scanning | error

  useEffect(() => {
    if (!active) return undefined

    let cancelled = false
    const scanner = new Html5Qrcode(containerId)
    scannerRef.current = scanner
    setStatus('starting')

    scanner
      .start(
        { facingMode: 'environment' },
        { fps: 10, qrbox: { width: 240, height: 240 } },
        (decodedText) => {
          const now = Date.now()
          const last = lastScanRef.current
          // Ignore repeat scans of the same code within 4 seconds
          if (last.text === decodedText && now - last.time < 4000) return
          lastScanRef.current = { text: decodedText, time: now }
          onScan(decodedText)
        },
        () => {
          // per-frame decode failure - ignored, this fires constantly while searching
        }
      )
      .then(() => {
        if (!cancelled) setStatus('scanning')
      })
      .catch(() => {
        if (!cancelled) setStatus('error')
      })

    return () => {
      cancelled = true
      if (scannerRef.current) {
        scannerRef.current.stop().catch(() => {}).finally(() => {
          scannerRef.current?.clear()
        })
      }
    }
  }, [active])

  return (
    <div className="flex flex-col items-center gap-4">
      <div className="relative w-full max-w-sm aspect-square rounded-2xl overflow-hidden border border-white/10 bg-ink-900">
        <div id={containerId} className="w-full h-full" />
        {status !== 'scanning' && (
          <div className="absolute inset-0 flex items-center justify-center bg-ink-950/70 text-sm text-slate-400">
            {status === 'error' ? 'Camera access denied or unavailable' : 'Starting camera...'}
          </div>
        )}
      </div>
      <p className="text-xs text-slate-500">Point the camera at a student's QR code</p>
    </div>
  )
}
