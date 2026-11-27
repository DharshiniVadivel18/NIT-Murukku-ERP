import React from 'react'
import { X } from 'lucide-react'

export const Modal = ({ isOpen, onClose, title, children, footer, maxWidth = 'max-w-lg' }) => {
  if (!isOpen) return null

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/50 backdrop-blur-sm animate-fade-in">
      <div className={`bg-card w-full ${maxWidth} rounded-xl border border-border shadow-modal overflow-hidden flex flex-col max-h-[90vh]`}>
        <div className="px-6 py-4 border-b border-border flex items-center justify-between">
          <h3 className="font-semibold text-slate-900">{title}</h3>
          <button onClick={onClose} className="p-1 text-slate-400 hover:text-slate-600 rounded">
            <X className="w-5 h-5" />
          </button>
        </div>
        <div className="p-6 overflow-y-auto flex-1">{children}</div>
        {footer && <div className="px-6 py-3.5 bg-slate-50 border-t border-border flex justify-end gap-2">{footer}</div>}
      </div>
    </div>
  )
}
