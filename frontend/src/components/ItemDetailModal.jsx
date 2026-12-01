import React, { useState } from 'react';
import { api } from '../services/api';
import {
  X,
  MapPin,
  Calendar,
  User,
  Mail,
  Tag,
  Trash2,
  ShieldCheck,
  Clock,
  FileText,
  AlertCircle,
  GitCompare,
  HandHeart,
  Sparkles
} from 'lucide-react';

export const ItemDetailModal = ({ item, onClose, onDeleteSuccess, user, onClaimClick, onMatchesClick }) => {
  const isRecovered = item.status === 'RECOVERED';
  const isClosed = item.status === 'CLOSED';
  const isOpen = item.status === 'OPEN';

  // Check if current logged-in user is the reporter of this item
  const currentUserId = user?.id != null ? String(user.id) : null;
  const reporterId = item?.reporterId != null ? String(item.reporterId) : null;
  const isOwner = Boolean(
    currentUserId && reporterId && currentUserId === reporterId
  ) || Boolean(
    user?.username && item?.reporterName && user.username.toLowerCase() === item.reporterName.toLowerCase()
  ) || Boolean(
    user?.email && item?.reporterEmail && user.email.toLowerCase() === item.reporterEmail.toLowerCase()
  );

  const isAdmin = user && user.role === 'ROLE_ADMIN';
  const isReceived = item.custodyStatus === 'IN_STORAGE';
  const isClaimable = item.type === 'FOUND' && isOpen && !isRecovered && !isClosed && !isOwner && Boolean(user) && isReceived;
  const isClaimPending = item.status === 'CLAIM_PENDING';

  // Can delete if owner or admin, and report is not recovered, closed, or under pending claim
  const canDelete = (isOwner || isAdmin) && !isRecovered && !isClosed && !isClaimPending;
  const deleteDisabledReason = isRecovered
    ? 'Recovered items cannot be deleted to preserve recovery history.'
    : isClosed
    ? 'Closed items cannot be deleted.'
    : isClaimPending
    ? 'Cannot delete while ownership claims are pending review.'
    : null;

  const [deleting, setDeleting] = useState(false);
  const [error, setError] = useState('');
  const [showConfirmModal, setShowConfirmModal] = useState(false);

  // Admin Receive Item state
  const [showReceiveModal, setShowReceiveModal] = useState(false);
  const [receivedFrom, setReceivedFrom] = useState(item.reporterName || '');
  const [receiveCondition, setReceiveCondition] = useState(item.itemCondition || 'GOOD');
  const [receiveStorage, setReceiveStorage] = useState(item.storageLocation || 'Campus Security Central Locker 1');
  const [receiveNotes, setReceiveNotes] = useState('');
  const [receiveSubmitting, setReceiveSubmitting] = useState(false);
  const [receiveError, setReceiveError] = useState('');

  const handleReceiveSubmit = async (e) => {
    e.preventDefault();
    try {
      setReceiveSubmitting(true);
      setReceiveError('');
      const updated = await api.receiveItem(item.id, {
        receivedFrom: receivedFrom.trim(),
        itemCondition: receiveCondition.trim(),
        storageLocation: receiveStorage.trim(),
        intakeNotes: receiveNotes.trim()
      });
      setShowReceiveModal(false);
      // Update local item properties
      item.custodyStatus = updated.custodyStatus;
      item.itemCondition = updated.itemCondition;
      item.storageLocation = updated.storageLocation;
      item.custodyLog = updated.custodyLog;
      item.intakeAdminName = updated.intakeAdminName;
      item.physicalIntakeAt = updated.physicalIntakeAt;
    } catch (err) {
      setReceiveError(err.message || 'Failed to record item intake');
    } finally {
      setReceiveSubmitting(false);
    }
  };

  const handleDeleteConfirm = async () => {
    try {
      setDeleting(true);
      setError('');
      await api.deleteItem(item.id);
      setShowConfirmModal(false);
      onDeleteSuccess(item.id);
      onClose();
    } catch (err) {
      setError(err.message || 'Failed to delete report');
      setShowConfirmModal(false);
    } finally {
      setDeleting(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/80 backdrop-blur-md">
      <div className="bg-[#0b1120] border border-slate-800 rounded-3xl w-full max-w-2xl max-h-[90vh] overflow-y-auto p-6 md:p-8 shadow-2xl relative">
        <button
          onClick={onClose}
          className="absolute top-5 right-5 text-slate-400 hover:text-slate-200 text-sm font-bold w-8 h-8 rounded-full bg-slate-800/80 hover:bg-slate-700 flex items-center justify-center transition"
        >
          <X className="w-4 h-4" />
        </button>

        {/* Top Badges */}
        <div className="flex flex-wrap items-center gap-2 mb-3">
          <span
            className={`px-2.5 py-1 rounded-lg text-[11px] font-bold uppercase tracking-wider flex items-center gap-1.5 ${
              item.type === 'LOST'
                ? 'bg-rose-500/15 text-rose-400 border border-rose-500/30'
                : 'bg-emerald-500/15 text-emerald-400 border border-emerald-500/30'
            }`}
          >
            <span className={`w-1.5 h-1.5 rounded-full ${item.type === 'LOST' ? 'bg-rose-400' : 'bg-emerald-400'}`}></span>
            {item.type} REPORT
          </span>
          <span
            className={`px-2.5 py-0.5 rounded text-[11px] font-semibold border ${
              item.status === 'RECOVERED'
                ? 'bg-emerald-950/70 text-emerald-300 border-emerald-700/60'
                : item.status === 'CLAIM_PENDING'
                ? 'bg-amber-950/70 text-amber-300 border-amber-700/60'
                : 'bg-slate-800 text-slate-300 border-slate-700'
            }`}
          >
            Status: {item.status}
          </span>
          <span className="text-[11px] text-slate-500 font-mono">ID #{item.id}</span>
        </div>

        <h2 className="text-2xl font-extrabold text-white mb-3 tracking-tight">{item.title}</h2>

        {error && (
          <div className="p-3 mb-4 rounded-xl bg-rose-500/10 border border-rose-500/30 text-rose-400 text-xs flex items-center gap-2">
            <AlertCircle className="w-4 h-4 shrink-0" />
            <span>{error}</span>
          </div>
        )}

        {/* Image Display */}
        {item.imageUrl && (
          <div className="my-4 rounded-2xl overflow-hidden bg-slate-950 border border-slate-800/80 max-h-80 flex items-center justify-center relative">
            <img
              src={item.imageUrl}
              alt={item.title}
              className="max-h-80 w-auto object-contain"
              onError={(e) => { e.target.style.display = 'none'; }}
            />
          </div>
        )}

        {/* Verified Parameters Grid */}
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 my-4 p-4 rounded-2xl bg-slate-900/80 border border-slate-800 text-xs">
          <div className="flex items-center gap-2.5 text-slate-300">
            <Tag className="w-4 h-4 text-indigo-400 shrink-0" />
            <div>
              <span className="text-slate-500 block text-[10px] uppercase">Category</span>
              <span className="font-semibold text-white">{item.category}</span>
            </div>
          </div>
          <div className="flex items-center gap-2.5 text-slate-300">
            <Calendar className="w-4 h-4 text-indigo-400 shrink-0" />
            <div>
              <span className="text-slate-500 block text-[10px] uppercase">Incident Date</span>
              <span className="font-semibold text-white">{item.incidentDate}</span>
            </div>
          </div>
          <div className="flex items-center gap-2.5 text-slate-300">
            <MapPin className="w-4 h-4 text-indigo-400 shrink-0" />
            <div>
              <span className="text-slate-500 block text-[10px] uppercase">Campus Location</span>
              <span className="font-semibold text-white truncate max-w-xs">{item.location}</span>
            </div>
          </div>
          <div className="flex items-center gap-2.5 text-slate-300">
            <User className="w-4 h-4 text-indigo-400 shrink-0" />
            <div>
              <span className="text-slate-500 block text-[10px] uppercase">Submitted By</span>
              <span className="font-semibold text-white">{item.reporterName}</span>
            </div>
          </div>
          {item.contactInfo && (
            <div className="flex items-center gap-2.5 text-slate-300 sm:col-span-2 pt-2 border-t border-slate-800/80">
              <Mail className="w-4 h-4 text-indigo-400 shrink-0" />
              <div>
                <span className="text-slate-500 block text-[10px] uppercase">Contact Coordination</span>
                <span className="font-semibold text-white">{item.contactInfo}</span>
              </div>
            </div>
          )}
        </div>

        {/* Description section */}
        <div className="mb-4">
          <h4 className="text-[11px] font-bold text-slate-400 uppercase tracking-wider mb-2">Item Specifications & Context</h4>
          <div className="p-4 rounded-xl bg-slate-900/60 border border-slate-800 text-xs text-slate-300 leading-relaxed whitespace-pre-wrap">
            {item.description}
          </div>
        </div>

        {/* Custody, Storage & Condition Tracking */}
        {(item.custodyStatus || item.storageLocation || item.itemCondition || item.custodyLog) && (
          <div className="mb-6 p-4 rounded-2xl bg-slate-950/70 border border-slate-800/90 text-xs">
            <h4 className="text-[11px] font-bold text-indigo-400 uppercase tracking-wider mb-2.5 flex items-center gap-1.5">
              <span>Security Custody & Inventory Trail</span>
            </h4>
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-2.5 mb-3 text-[11px]">
              <div className="p-2.5 rounded-xl bg-slate-900/90 border border-slate-800">
                <span className="text-slate-500 block text-[10px] uppercase font-bold">Custody Status</span>
                <span className="font-semibold text-emerald-400">{item.custodyStatus || 'REPORTED'}</span>
              </div>
              <div className="p-2.5 rounded-xl bg-slate-900/90 border border-slate-800">
                <span className="text-slate-500 block text-[10px] uppercase font-bold">Physical Condition</span>
                <span className="font-semibold text-slate-200">{item.itemCondition || 'Standard / Uninspected'}</span>
              </div>
              <div className="p-2.5 rounded-xl bg-slate-900/90 border border-slate-800">
                <span className="text-slate-500 block text-[10px] uppercase font-bold">Storage Location</span>
                <span className="font-semibold text-cyan-300">{item.storageLocation || 'Awaiting Security Intake'}</span>
              </div>
            </div>
            {item.custodyLog && (
              <div className="mt-2">
                <span className="text-[10px] font-semibold text-slate-400 uppercase block mb-1">Custody Audit Log</span>
                <pre className="p-3 rounded-xl bg-slate-900/95 border border-slate-800 text-[11px] text-slate-300 font-mono whitespace-pre-wrap leading-relaxed max-h-36 overflow-y-auto">
                  {item.custodyLog}
                </pre>
              </div>
            )}
          </div>
        )}

        {/* Actions Toolbar */}
        <div className="flex flex-wrap items-center justify-between gap-3 pt-4 border-t border-slate-800">
          <div className="flex items-center gap-2">
            <button
              onClick={() => onMatchesClick(item)}
              className="py-2.5 px-4 rounded-xl bg-indigo-950/80 hover:bg-indigo-900 border border-indigo-700/50 text-indigo-200 text-xs font-semibold flex items-center gap-1.5 transition"
            >
              <GitCompare className="w-4 h-4 text-cyan-400" />
              <span>Smart Matches</span>
            </button>

            {isAdmin && item.type === 'FOUND' && !isRecovered && !isReceived && (
              <button
                onClick={() => setShowReceiveModal(true)}
                className="py-2.5 px-4 rounded-xl bg-gradient-to-r from-amber-600 to-orange-600 hover:from-amber-500 hover:to-orange-500 text-white text-xs font-semibold shadow-md shadow-amber-600/25 flex items-center gap-1.5 transition"
                title="Log physical intake from student finder into security custody"
              >
                <ShieldCheck className="w-4 h-4" />
                <span>Receive Item</span>
              </button>
            )}

            {isClaimable && (
              <button
                onClick={() => onClaimClick(item)}
                className="py-2.5 px-4 rounded-xl bg-gradient-to-r from-emerald-600 to-teal-600 hover:from-emerald-500 hover:to-teal-500 text-white text-xs font-semibold shadow-md shadow-emerald-600/25 flex items-center gap-1.5 transition"
              >
                <HandHeart className="w-4 h-4" />
                <span>Submit Claim</span>
              </button>
            )}

            {!isReceived && item.type === 'FOUND' && !isRecovered && (
              <span className="text-[11px] text-amber-400 bg-amber-950/40 border border-amber-800/60 px-2.5 py-1.5 rounded-xl font-medium flex items-center gap-1">
                <Clock className="w-3.5 h-3.5" />
                <span>Claims open upon admin physical intake</span>
              </span>
            )}
          </div>

          <div className="flex items-center gap-2">
            {(isOwner || isAdmin) && (
              <div className="relative group">
                <button
                  onClick={() => setShowConfirmModal(true)}
                  disabled={!canDelete || deleting}
                  className={`py-2.5 px-3.5 rounded-xl border text-xs font-semibold flex items-center gap-1.5 transition ${
                    !canDelete
                      ? 'bg-slate-900/60 border-slate-800 text-slate-500 cursor-not-allowed opacity-60'
                      : 'bg-rose-950/60 hover:bg-rose-900 border-rose-800/50 text-rose-300 shadow-sm shadow-rose-950/30'
                  }`}
                  title={deleteDisabledReason || (isAdmin && !isOwner ? 'Admin Delete Report' : 'Delete Report')}
                >
                  <Trash2 className="w-3.5 h-3.5" />
                  <span>{isAdmin && !isOwner ? 'Admin Delete' : 'Delete Report'}</span>
                </button>
                {deleteDisabledReason && (
                  <div className="absolute bottom-full right-0 mb-2 hidden group-hover:block w-56 p-2 rounded-lg bg-slate-900 border border-slate-700 text-[11px] text-slate-300 shadow-xl z-10 pointer-events-none">
                    {deleteDisabledReason}
                  </div>
                )}
              </div>
            )}
            <button
              onClick={onClose}
              className="py-2.5 px-4 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300 text-xs font-semibold transition"
            >
              Close
            </button>
          </div>
        </div>

        {/* Confirmation Dialog Modal */}
        {showConfirmModal && (
          <div className="fixed inset-0 z-60 flex items-center justify-center p-4 bg-black/85 backdrop-blur-sm animate-in fade-in duration-200">
            <div className="bg-[#0f172a] border border-rose-500/30 rounded-2xl max-w-md w-full p-6 shadow-2xl relative text-left">
              <div className="flex items-start gap-4">
                <div className="w-10 h-10 rounded-xl bg-rose-500/15 border border-rose-500/30 flex items-center justify-center text-rose-400 shrink-0">
                  <AlertCircle className="w-5 h-5" />
                </div>
                <div>
                  <h3 className="text-base font-bold text-white mb-1">
                    Delete Report Permanently?
                  </h3>
                  <p className="text-xs text-slate-400 leading-relaxed mb-3">
                    Are you sure you want to delete <span className="font-semibold text-slate-200">"{item.title}"</span>?
                    {isAdmin && !isOwner && (
                      <span className="block mt-1 text-amber-400 font-medium">
                        You are performing this action as a Campus Administrator.
                      </span>
                    )}
                    This action will permanently remove the report, its match records, and associated notifications. This action cannot be undone.
                  </p>
                  <div className="text-[11px] text-slate-500 bg-slate-900/80 p-2.5 rounded-lg border border-slate-800 mb-4">
                    Report ID: <span className="font-mono text-slate-400">#{item.id}</span> â€¢ Type: <span className="font-semibold text-slate-300">{item.type}</span>
                  </div>
                </div>
              </div>

              <div className="flex items-center justify-end gap-2.5 mt-2 pt-3 border-t border-slate-800">
                <button
                  type="button"
                  disabled={deleting}
                  onClick={() => setShowConfirmModal(false)}
                  className="py-2 px-4 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300 text-xs font-semibold transition disabled:opacity-50"
                >
                  Cancel
                </button>
                <button
                  type="button"
                  disabled={deleting}
                  onClick={handleDeleteConfirm}
                  className="py-2 px-4 rounded-xl bg-rose-600 hover:bg-rose-500 text-white text-xs font-semibold shadow-lg shadow-rose-600/30 flex items-center gap-1.5 transition disabled:opacity-50"
                >
                  <Trash2 className="w-3.5 h-3.5" />
                  <span>{deleting ? 'Deleting Report...' : 'Yes, Delete Report'}</span>
                </button>
              </div>
            </div>
          </div>
        )}

        {/* ADMIN RECEIVE ITEM MODAL */}
        {showReceiveModal && (
          <div className="fixed inset-0 z-60 flex items-center justify-center p-4 bg-black/85 backdrop-blur-sm animate-in fade-in duration-200">
            <div className="bg-[#0f172a] border border-amber-500/30 rounded-3xl max-w-lg w-full p-6 shadow-2xl relative text-left">
              <button
                onClick={() => setShowReceiveModal(false)}
                className="absolute top-5 right-5 text-slate-400 hover:text-slate-200 text-sm font-bold w-8 h-8 rounded-full bg-slate-800/80 hover:bg-slate-700 flex items-center justify-center transition"
              >
                <X className="w-4 h-4" />
              </button>

              <div className="flex items-center gap-2.5 mb-2 text-amber-400">
                <div className="p-2 rounded-xl bg-amber-500/15 border border-amber-500/30">
                  <ShieldCheck className="w-6 h-6 text-amber-400" />
                </div>
                <div>
                  <h3 className="text-lg font-bold text-white tracking-tight">Admin Intake: Receive Found Item</h3>
                  <p className="text-xs text-slate-400">Record physical handover from finder into secure campus storage</p>
                </div>
              </div>

              {receiveError && (
                <div className="my-3 p-3 rounded-xl bg-rose-500/10 border border-rose-500/30 text-rose-400 text-xs flex items-center gap-2">
                  <AlertCircle className="w-4 h-4 shrink-0" />
                  <span>{receiveError}</span>
                </div>
              )}

              <form onSubmit={handleReceiveSubmit} className="space-y-3.5 mt-4">
                <div>
                  <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1">
                    Received From (Student / Staff Finder) *
                  </label>
                  <input
                    type="text"
                    required
                    value={receivedFrom}
                    onChange={(e) => setReceivedFrom(e.target.value)}
                    placeholder="e.g. John Doe (STU-8821) or Library Helpdesk"
                    className="w-full px-3.5 py-2.5 rounded-xl bg-slate-900 border border-slate-800 text-slate-200 text-xs focus:outline-none focus:border-amber-500 transition"
                  />
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                  <div>
                    <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1">
                      Item Physical Condition *
                    </label>
                    <select
                      value={receiveCondition}
                      onChange={(e) => setReceiveCondition(e.target.value)}
                      className="w-full px-3.5 py-2.5 rounded-xl bg-slate-900 border border-slate-800 text-slate-200 text-xs focus:outline-none focus:border-amber-500 transition"
                    >
                      <option value="EXCELLENT">EXCELLENT (Like new)</option>
                      <option value="GOOD">GOOD (Minor wear)</option>
                      <option value="FAIR">FAIR (Noticeable scratches)</option>
                      <option value="DAMAGED">DAMAGED (Cracked/broken)</option>
                    </select>
                  </div>

                  <div>
                    <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1">
                      Secure Storage Location *
                    </label>
                    <input
                      type="text"
                      required
                      value={receiveStorage}
                      onChange={(e) => setReceiveStorage(e.target.value)}
                      placeholder="e.g. Vault Locker 4B"
                      className="w-full px-3.5 py-2.5 rounded-xl bg-slate-900 border border-slate-800 text-slate-200 text-xs focus:outline-none focus:border-amber-500 transition"
                    />
                  </div>
                </div>

                <div>
                  <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1">
                    Intake Notes & Verification Details
                  </label>
                  <textarea
                    rows="2"
                    value={receiveNotes}
                    onChange={(e) => setReceiveNotes(e.target.value)}
                    placeholder="Turned in to security desk, all ports/screens checked..."
                    className="w-full px-3.5 py-2.5 rounded-xl bg-slate-900 border border-slate-800 text-slate-200 text-xs focus:outline-none focus:border-amber-500 transition leading-relaxed resize-none"
                  />
                </div>

                <div className="p-3 rounded-xl bg-amber-500/10 border border-amber-500/20 text-amber-300 text-[11px] leading-relaxed">
                  â„¹ï¸ Confirming receipt will set <strong>custodyStatus = IN_STORAGE</strong>, record your admin signature in the custody log, and <strong>allow verified claims to be submitted</strong>.
                </div>

                <div className="flex items-center justify-end gap-2.5 pt-3 border-t border-slate-800">
                  <button
                    type="button"
                    disabled={receiveSubmitting}
                    onClick={() => setShowReceiveModal(false)}
                    className="py-2 px-4 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300 text-xs font-semibold transition disabled:opacity-50"
                  >
                    Cancel
                  </button>
                  <button
                    type="submit"
                    disabled={receiveSubmitting}
                    className="py-2.5 px-4 rounded-xl bg-gradient-to-r from-amber-600 to-orange-600 hover:from-amber-500 hover:to-orange-500 text-white text-xs font-semibold shadow-lg shadow-amber-600/30 flex items-center gap-1.5 transition disabled:opacity-50"
                  >
                    <ShieldCheck className="w-4 h-4" />
                    <span>{receiveSubmitting ? 'Recording Intake...' : 'Confirm Receipt & Open Claims'}</span>
                  </button>
                </div>
              </form>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};
