import React, { useState } from 'react';
import { api } from '../services/api';
import { ShieldCheck, Upload, AlertCircle, CheckCircle, X, Info } from 'lucide-react';

export const ClaimModal = ({ item, onClose, onSuccess }) => {
  const [proofDescription, setProofDescription] = useState('');
  const [studentIdNumber, setStudentIdNumber] = useState('');
  const [evidenceFile, setEvidenceFile] = useState(null);
  const [evidencePreview, setEvidencePreview] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const handleFileChange = (e) => {
    const file = e.target.files[0];
    if (file) {
      if (file.size > 10 * 1024 * 1024) {
        setError('Evidence file must be under 10MB.');
        return;
      }
      setEvidenceFile(file);
      setEvidencePreview(URL.createObjectURL(file));
      setError('');
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const data = new FormData();
      data.append('itemId', item.id);
      data.append('proofDescription', proofDescription);
      if (studentIdNumber.trim()) {
        data.append('studentIdNumber', studentIdNumber.trim());
      }
      if (evidenceFile) data.append('evidenceImage', evidenceFile);

      const claim = await api.createClaim(data);
      setSuccess('Claim submitted successfully! The campus administration and finder have received your ownership claim.');
      setTimeout(() => {
        onSuccess(claim);
        onClose();
      }, 1500);
    } catch (err) {
      setError(err.message || 'Failed to submit claim');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/80 backdrop-blur-md">
      <div className="bg-[#0b1120] border border-slate-800 rounded-3xl w-full max-w-lg p-6 md:p-8 shadow-2xl relative">
        <button
          onClick={onClose}
          className="absolute top-5 right-5 text-slate-400 hover:text-slate-200 text-sm font-bold w-8 h-8 rounded-full bg-slate-800/80 hover:bg-slate-700 flex items-center justify-center transition"
        >
          <X className="w-4 h-4" />
        </button>

        <div className="flex items-center gap-2 text-emerald-400 mb-2">
          <div className="p-1.5 rounded-lg bg-emerald-500/10 border border-emerald-500/20">
            <ShieldCheck className="w-5 h-5 text-emerald-400" />
          </div>
          <div>
            <h2 className="text-xl font-bold text-white tracking-tight">Claim Item Ownership</h2>
            <p className="text-[11px] text-slate-400">Cryptographic audit & verification</p>
          </div>
        </div>

        <div className="p-3 my-4 rounded-xl bg-slate-900/90 border border-slate-800 text-xs text-slate-300 flex items-start gap-2.5">
          <Info className="w-4 h-4 text-indigo-400 shrink-0 mt-0.5" />
          <div>
            Claiming: <span className="font-semibold text-white">"{item.title}"</span>
            <div className="text-[11px] text-slate-400 mt-0.5">Found at: {item.location} ({item.incidentDate})</div>
          </div>
        </div>

        {error && (
          <div className="p-3 mb-4 rounded-xl bg-rose-500/10 border border-rose-500/30 text-rose-400 text-xs flex items-center gap-2">
            <AlertCircle className="w-4 h-4 shrink-0" />
            <span>{error}</span>
          </div>
        )}

        {success && (
          <div className="p-3 mb-4 rounded-xl bg-emerald-500/10 border border-emerald-500/30 text-emerald-400 text-xs flex items-center gap-2">
            <CheckCircle className="w-4 h-4 shrink-0" />
            <span>{success}</span>
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-[11px] font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
              Student / University ID Number *
            </label>
            <input
              type="text"
              required
              placeholder="e.g. STU-2024-8841"
              value={studentIdNumber}
              onChange={(e) => setStudentIdNumber(e.target.value)}
              className="w-full px-4 py-2.5 rounded-xl bg-slate-900/80 border border-slate-700/80 text-slate-100 placeholder-slate-500 text-xs focus:outline-none focus:border-emerald-500 transition"
            />
          </div>

          <div>
            <label className="block text-[11px] font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
              Specific Proof of Ownership *
            </label>
            <textarea
              required
              rows="4"
              placeholder="State unique identifying marks: serial number or last digits, laptop desktop wallpaper, lock screen message, wallet contents, specific keychains..."
              value={proofDescription}
              onChange={(e) => setProofDescription(e.target.value)}
              className="w-full px-4 py-2.5 rounded-xl bg-slate-900/80 border border-slate-700/80 text-slate-100 placeholder-slate-500 text-xs focus:outline-none focus:border-emerald-500 transition leading-relaxed"
            ></textarea>
          </div>

          <div>
            <label className="block text-[11px] font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
              Evidence Document (Receipt, Box Photo, University ID)
            </label>
            <div className="flex items-center gap-4">
              <label className="cursor-pointer py-2.5 px-4 rounded-xl bg-slate-900/80 border border-dashed border-slate-700 hover:border-emerald-500 flex items-center gap-2 text-xs text-slate-300 hover:text-white transition">
                <Upload className="w-3.5 h-3.5 text-emerald-400" />
                <span>Upload Evidence</span>
                <input
                  type="file"
                  accept="image/jpeg,image/png,image/webp"
                  onChange={handleFileChange}
                  className="hidden"
                />
              </label>
              {evidencePreview && (
                <div className="relative w-12 h-12 rounded-xl overflow-hidden border border-slate-700 bg-slate-900">
                  <img src={evidencePreview} alt="Preview" className="w-full h-full object-cover" />
                  <button
                    type="button"
                    onClick={() => { setEvidenceFile(null); setEvidencePreview(null); }}
                    className="absolute top-0 right-0 bg-rose-600 text-white text-[9px] w-3.5 h-3.5 flex items-center justify-center rounded-bl"
                  >
                    ✕
                  </button>
                </div>
              )}
            </div>
          </div>

          <div className="flex items-center justify-end gap-3 pt-4 border-t border-slate-800">
            <button
              type="button"
              onClick={onClose}
              className="px-4 py-2 rounded-xl text-xs font-semibold text-slate-400 hover:text-slate-200 hover:bg-slate-800 transition"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={loading}
              className="px-5 py-2.5 rounded-xl text-xs font-semibold bg-gradient-to-r from-emerald-600 to-teal-600 hover:from-emerald-500 hover:to-teal-500 text-white shadow-lg shadow-emerald-600/25 transition disabled:opacity-50 flex items-center gap-2"
            >
              {loading ? 'Submitting...' : 'Confirm & Transmit Claim'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
