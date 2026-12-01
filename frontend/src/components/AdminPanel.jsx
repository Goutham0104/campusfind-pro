import React, { useEffect, useState } from 'react';
import { api } from '../services/api';
import {
  Users,
  Package,
  CheckCircle,
  Clock,
  AlertTriangle,
  ShieldCheck,
  TrendingUp,
  FileCheck2,
  Search,
  ExternalLink,
  Shield,
  Activity,
  Layers,
  X,
  XCircle,
  AlertCircle,
  Eye
} from 'lucide-react';

export const AdminPanel = () => {
  const [stats, setStats] = useState(null);
  const [users, setUsers] = useState([]);
  const [claims, setClaims] = useState([]);
  const [activeTab, setActiveTab] = useState('overview'); // overview, users, claims
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Verification modal state
  const [reviewModalClaim, setReviewModalClaim] = useState(null);
  const [reviewAction, setReviewAction] = useState('APPROVED'); // APPROVED or REJECTED
  const [verificationNotes, setVerificationNotes] = useState('');
  const [reviewSubmitting, setReviewSubmitting] = useState(false);
  const [reviewError, setReviewError] = useState('');

  // Inventory Intake state
  const [foundItems, setFoundItems] = useState([]);
  const [receiveModalItem, setReceiveModalItem] = useState(null);
  const [intakeReceivedFrom, setIntakeReceivedFrom] = useState('');
  const [intakeCondition, setIntakeCondition] = useState('GOOD');
  const [intakeStorage, setIntakeStorage] = useState('Campus Security Central Locker 1');
  const [intakeNotes, setIntakeNotes] = useState('');
  const [intakeSubmitting, setIntakeSubmitting] = useState(false);
  const [intakeError, setIntakeError] = useState('');

  // Handover modal state
  const [handoverModalClaim, setHandoverModalClaim] = useState(null);
  const [handoverStudentId, setHandoverStudentId] = useState('');
  const [handoverVerifiedId, setHandoverVerifiedId] = useState(false);
  const [handoverAcknowledgment, setHandoverAcknowledgment] = useState('');
  const [handoverNotes, setHandoverNotes] = useState('');
  const [handoverSubmitting, setHandoverSubmitting] = useState(false);
  const [handoverError, setHandoverError] = useState('');

  const loadData = async () => {
    try {
      setLoading(true);
      const [statsData, usersData, claimsData, foundItemsData] = await Promise.all([
        api.getAdminStats(),
        api.getAdminUsers(),
        api.getAdminClaims(),
        api.getItems({ type: 'FOUND', size: 50 })
      ]);
      setStats(statsData);
      setUsers(usersData);
      setClaims(claimsData);
      setFoundItems(foundItemsData?.content || []);
    } catch (err) {
      setError(err.message || 'Failed to load administration data');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleToggleUser = async (id) => {
    try {
      await api.toggleUserStatus(id);
      loadData();
    } catch (err) {
      alert(err.message || 'Failed to toggle status');
    }
  };

  const openReviewModal = (claim, action) => {
    setReviewModalClaim(claim);
    setReviewAction(action);
    setVerificationNotes(
      action === 'APPROVED'
        ? 'Verified ownership against unique markings and item details.'
        : 'Evidence provided is insufficient to verify ownership.'
    );
    setReviewError('');
  };

  const openReceiveModal = (item) => {
    setReceiveModalItem(item);
    setIntakeReceivedFrom(item.reporterName || '');
    setIntakeCondition(item.itemCondition || 'GOOD');
    setIntakeStorage(item.storageLocation || 'Campus Security Central Locker 1');
    setIntakeNotes('Turned in by student finder to security desk. Condition verified.');
    setIntakeError('');
  };

  const submitReceive = async (e) => {
    if (e) e.preventDefault();
    if (!receiveModalItem) return;

    try {
      setIntakeSubmitting(true);
      setIntakeError('');
      await api.receiveItem(receiveModalItem.id, {
        receivedFrom: intakeReceivedFrom.trim(),
        itemCondition: intakeCondition.trim(),
        storageLocation: intakeStorage.trim(),
        intakeNotes: intakeNotes.trim()
      });
      setReceiveModalItem(null);
      loadData();
    } catch (err) {
      setIntakeError(err.message || 'Failed to record intake');
    } finally {
      setIntakeSubmitting(false);
    }
  };

  const openHandoverModal = (claim) => {
    setHandoverModalClaim(claim);
    setHandoverStudentId(claim.studentIdNumber || '');
    setHandoverVerifiedId(true);
    setHandoverAcknowledgment(`I, ${claim.claimantName}, confirm receipt of this item in satisfactory condition.`);
    setHandoverNotes(`Handover conducted in person at Security Office. Student ID verified.`);
    setHandoverError('');
  };

  const submitHandover = async (e) => {
    if (e) e.preventDefault();
    if (!handoverModalClaim) return;

    if (!handoverVerifiedId) {
      setHandoverError('You must check and verify the student photo ID card before completing handover.');
      return;
    }
    if (!handoverAcknowledgment || !handoverAcknowledgment.trim()) {
      setHandoverError('Claimant collection acknowledgement receipt statement is required.');
      return;
    }

    try {
      setHandoverSubmitting(true);
      setHandoverError('');
      await api.confirmHandover(handoverModalClaim.id, {
        studentIdNumber: handoverStudentId.trim(),
        verifiedIdentity: true,
        collectionAcknowledgment: handoverAcknowledgment.trim(),
        handoverNotes: handoverNotes.trim()
      });
      setHandoverModalClaim(null);
      loadData();
    } catch (err) {
      setHandoverError(err.message || 'Failed to confirm physical handover');
    } finally {
      setHandoverSubmitting(false);
    }
  };

  const submitReviewClaim = async (e) => {
    if (e) e.preventDefault();
    if (!reviewModalClaim) return;

    if (!verificationNotes || !verificationNotes.trim()) {
      setReviewError('Verification notes are strictly required before finalizing review.');
      return;
    }

    // Require admin to verify ownership evidence before approving a claim
    if (reviewAction === 'APPROVED') {
      const proof = reviewModalClaim.proofDescription || '';
      const hasDoc = Boolean(reviewModalClaim.evidenceImageUrl);
      const hasSubstantialNarrative = proof.trim().length >= 10;
      if (!hasSubstantialNarrative && !hasDoc) {
        setReviewError('Ownership evidence is insufficient for approval. The claim must remain PENDING until valid ownership proof or evidence documents are provided.');
        return;
      }
    }

    try {
      setReviewSubmitting(true);
      setReviewError('');
      await api.reviewClaim(reviewModalClaim.id, reviewAction, verificationNotes.trim());
      setReviewModalClaim(null);
      loadData();
    } catch (err) {
      setReviewError(err.message || 'Failed to review claim');
    } finally {
      setReviewSubmitting(false);
    }
  };

  const handleKeepPending = (claim) => {
    alert(`Claim #${claim.id} remains PENDING. Ownership evidence is insufficient for approval until claimant provides further proof.`);
  };

  if (loading) {
    return (
      <div className="py-20 flex flex-col items-center justify-center text-slate-400 gap-3">
        <div className="w-8 h-8 border-2 border-purple-500 border-t-transparent rounded-full animate-spin"></div>
        <span className="text-xs font-mono">Loading university governance telemetry...</span>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Admin Header */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 pb-5 border-b border-slate-800">
        <div>
          <div className="flex items-center gap-2 mb-1">
            <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-purple-950/90 text-purple-300 border border-purple-800">
              Campus Security & Ops
            </span>
            <span className="text-xs text-slate-500 font-mono">Elevated Privileges</span>
          </div>
          <h2 className="text-2xl font-extrabold text-white tracking-tight flex items-center gap-2.5">
            <ShieldCheck className="w-6 h-6 text-purple-400" />
            Administration & Governance Center
          </h2>
          <p className="text-xs text-slate-400 mt-0.5">
            Real-time analytics, user access controls, and claim verification
          </p>
        </div>

        {/* Tab switch pills */}
        <div className="flex p-1 bg-slate-900 rounded-xl border border-slate-800 text-xs self-start md:self-auto">
          <button
            onClick={() => setActiveTab('overview')}
            className={`py-1.5 px-3.5 rounded-lg font-semibold transition ${
              activeTab === 'overview'
                ? 'bg-gradient-to-r from-purple-600 to-indigo-600 text-white shadow-md'
                : 'text-slate-400 hover:text-white'
            }`}
          >
            Overview
          </button>
          <button
            onClick={() => setActiveTab('intake')}
            className={`py-1.5 px-3.5 rounded-lg font-semibold transition flex items-center gap-1.5 ${
              activeTab === 'intake'
                ? 'bg-gradient-to-r from-purple-600 to-indigo-600 text-white shadow-md'
                : 'text-slate-400 hover:text-white'
            }`}
          >
            <span>Intake</span>
            <span className="px-1.5 py-0.2 rounded-full bg-slate-800 text-[10px] font-mono text-amber-300">
              {foundItems.filter(i => i.custodyStatus !== 'IN_STORAGE' && i.status !== 'RECOVERED').length}
            </span>
          </button>
          <button
            onClick={() => setActiveTab('claims')}
            className={`py-1.5 px-3.5 rounded-lg font-semibold transition flex items-center gap-1.5 ${
              activeTab === 'claims'
                ? 'bg-gradient-to-r from-purple-600 to-indigo-600 text-white shadow-md'
                : 'text-slate-400 hover:text-white'
            }`}
          >
            <span>Claims</span>
            <span className="px-1.5 py-0.2 rounded-full bg-slate-800 text-[10px] font-mono">
              {claims.length}
            </span>
          </button>
          <button
            onClick={() => setActiveTab('users')}
            className={`py-1.5 px-3.5 rounded-lg font-semibold transition flex items-center gap-1.5 ${
              activeTab === 'users'
                ? 'bg-gradient-to-r from-purple-600 to-indigo-600 text-white shadow-md'
                : 'text-slate-400 hover:text-white'
            }`}
          >
            <span>Directory</span>
            <span className="px-1.5 py-0.2 rounded-full bg-slate-800 text-[10px] font-mono">
              {users.length}
            </span>
          </button>
        </div>
      </div>

      {error && (
        <div className="p-4 rounded-xl bg-rose-500/10 border border-rose-500/30 text-rose-400 text-xs">
          {error}
        </div>
      )}

      {/* OVERVIEW TAB */}
      {activeTab === 'overview' && stats && (
        <div className="space-y-6">
          {/* Key Stat Cards */}
          <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
            <div className="bg-[#0d1424] border border-slate-800/80 rounded-2xl p-4 md:p-5 relative overflow-hidden">
              <span className="text-[11px] font-bold text-slate-400 uppercase tracking-wider block">Total Catalog Items</span>
              <div className="text-3xl font-extrabold text-white mt-1.5 tracking-tight">{stats.totalItems}</div>
              <div className="flex items-center gap-1.5 text-[11px] text-indigo-400 mt-2 font-medium">
                <Layers className="w-3.5 h-3.5" />
                <span>Lost & Found aggregate</span>
              </div>
            </div>

            <div className="bg-[#0d1424] border border-slate-800/80 rounded-2xl p-4 md:p-5">
              <span className="text-[11px] font-bold text-rose-400 uppercase tracking-wider block">Active Lost Reports</span>
              <div className="text-3xl font-extrabold text-rose-300 mt-1.5 tracking-tight">{stats.totalLost}</div>
              <span className="text-[11px] text-slate-500 mt-2 block font-medium">Awaiting retrieval</span>
            </div>

            <div className="bg-[#0d1424] border border-slate-800/80 rounded-2xl p-4 md:p-5">
              <span className="text-[11px] font-bold text-emerald-400 uppercase tracking-wider block">Found Items In Custody</span>
              <div className="text-3xl font-extrabold text-emerald-300 mt-1.5 tracking-tight">{stats.totalFound}</div>
              <span className="text-[11px] text-slate-500 mt-2 block font-medium">Available for claiming</span>
            </div>

            <div className="bg-[#0d1424] border border-slate-800/80 rounded-2xl p-4 md:p-5">
              <span className="text-[11px] font-bold text-cyan-400 uppercase tracking-wider block">Recovered Items</span>
              <div className="text-3xl font-extrabold text-cyan-300 mt-1.5 tracking-tight">{stats.totalRecovered}</div>
              <span className="text-[11px] text-emerald-400 mt-2 block font-medium">100% Verified returns</span>
            </div>
          </div>

          {/* Secondary Telemetry */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
            <div className="bg-[#0d1424] border border-slate-800/80 rounded-2xl p-5">
              <h3 className="text-sm font-bold text-slate-200 mb-3 flex items-center gap-2">
                <TrendingUp className="w-4 h-4 text-purple-400" />
                Inventory Category Distribution
              </h3>
              <div className="space-y-2">
                {Object.entries(stats.categoryDistribution || {}).map(([cat, count]) => (
                  <div key={cat} className="flex items-center justify-between text-xs py-1.5 border-b border-slate-800/60">
                    <span className="text-slate-300 font-medium">{cat}</span>
                    <span className="font-mono text-xs text-indigo-400 font-bold px-2 py-0.5 rounded-md bg-slate-900 border border-slate-800">
                      {count} items
                    </span>
                  </div>
                ))}
              </div>
            </div>

            <div className="bg-[#0d1424] border border-slate-800/80 rounded-2xl p-5 flex flex-col justify-between">
              <div>
                <h3 className="text-sm font-bold text-slate-200 mb-2 flex items-center gap-2">
                  <Clock className="w-4 h-4 text-amber-400" />
                  Claims Verification Status
                </h3>
                <p className="text-xs text-slate-400 mb-4 leading-relaxed">
                  Pending ownership claims requiring staff inspection, serial verification, and evidence confirmation.
                </p>
                <div className="p-4 rounded-xl bg-slate-900/90 border border-slate-800 flex items-center justify-between">
                  <span className="text-xs text-slate-300 font-medium">Pending Claim Reviews:</span>
                  <span className="text-xl font-bold text-amber-400 font-mono">{stats.pendingClaims}</span>
                </div>
              </div>

              <button
                onClick={() => setActiveTab('claims')}
                className="w-full mt-5 py-2.5 px-4 rounded-xl bg-gradient-to-r from-purple-600 to-indigo-600 hover:from-purple-500 hover:to-indigo-500 text-white text-xs font-semibold shadow-md shadow-purple-600/25 transition"
              >
                Launch Claims Management Queue
              </button>
            </div>
          </div>
        </div>
      )}

      {/* INTAKE TAB */}
      {activeTab === 'intake' && (
        <div className="bg-[#0d1424] border border-slate-800/80 rounded-2xl overflow-hidden shadow-xl">
          <div className="p-4 border-b border-slate-800/80 font-bold text-sm text-slate-200 flex items-center justify-between">
            <span className="flex items-center gap-2">
              <ShieldCheck className="w-4 h-4 text-amber-400" />
              <span>Found Items Intake & Secure Custody Register ({foundItems.length})</span>
            </span>
            <span className="text-xs text-slate-400 font-normal">Physical receipt & storage logging</span>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs text-slate-300">
              <thead className="bg-[#090e1c] text-slate-400 uppercase text-[10px] tracking-wider border-b border-slate-800">
                <tr>
                  <th className="p-3.5">Found Item</th>
                  <th className="p-3.5">Reported By / Location</th>
                  <th className="p-3.5">Custody Status</th>
                  <th className="p-3.5">Condition</th>
                  <th className="p-3.5">Storage Locker</th>
                  <th className="p-3.5">Intake Admin & Time</th>
                  <th className="p-3.5 text-right">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800/60">
                {foundItems.length === 0 ? (
                  <tr>
                    <td colSpan="7" className="p-8 text-center text-slate-500">
                      No found items reported.
                    </td>
                  </tr>
                ) : (
                  foundItems.map((item) => {
                    const isReceived = item.custodyStatus === 'IN_STORAGE';
                    const isRecovered = item.status === 'RECOVERED';
                    return (
                      <tr key={item.id} className="hover:bg-slate-800/30 transition">
                        <td className="p-3.5">
                          <div className="font-bold text-white max-w-xs truncate">{item.title}</div>
                          <div className="text-[10px] text-slate-400">{item.category} â€¢ ID #{item.id}</div>
                        </td>
                        <td className="p-3.5">
                          <div className="text-slate-200 font-medium">{item.reporterName}</div>
                          <div className="text-[10px] text-slate-400 truncate max-w-xs">{item.location} ({item.incidentDate})</div>
                        </td>
                        <td className="p-3.5">
                          <span
                            className={`px-2.5 py-0.5 rounded-md text-[10px] font-bold ${
                              isRecovered
                                ? 'bg-teal-950/80 text-teal-300 border border-teal-800'
                                : isReceived
                                ? 'bg-emerald-950/80 text-emerald-300 border border-emerald-800'
                                : 'bg-amber-950/80 text-amber-300 border border-amber-800 animate-pulse'
                            }`}
                          >
                            {isRecovered ? 'RECOVERED' : item.custodyStatus || 'REPORTED'}
                          </span>
                        </td>
                        <td className="p-3.5 font-medium text-slate-200">
                          {item.itemCondition || 'â€”'}
                        </td>
                        <td className="p-3.5 text-cyan-300 font-mono text-[11px]">
                          {item.storageLocation || 'Awaiting Intake'}
                        </td>
                        <td className="p-3.5 text-slate-400 text-[11px]">
                          {item.intakeAdminName ? (
                            <div>
                              <span className="text-slate-200 block">{item.intakeAdminName}</span>
                              <span className="text-[10px] font-mono text-slate-500">
                                {item.physicalIntakeAt ? new Date(item.physicalIntakeAt).toLocaleString() : ''}
                              </span>
                            </div>
                          ) : (
                            <span className="text-amber-500/80 font-medium">Pending Physical Handover</span>
                          )}
                        </td>
                        <td className="p-3.5 text-right whitespace-nowrap">
                          {!isReceived && !isRecovered ? (
                            <button
                              onClick={() => openReceiveModal(item)}
                              className="px-3 py-1.5 rounded-lg bg-gradient-to-r from-amber-600 to-orange-600 hover:from-amber-500 hover:to-orange-500 text-white font-semibold text-[11px] transition shadow-md shadow-amber-600/25 flex items-center gap-1.5 inline-flex"
                              title="Record physical receipt of found item from student finder"
                            >
                              <ShieldCheck className="w-3.5 h-3.5" />
                              <span>Receive Item</span>
                            </button>
                          ) : (
                            <span className="text-[11px] text-emerald-400 font-semibold flex items-center justify-end gap-1">
                              <CheckCircle className="w-3.5 h-3.5" />
                              <span>In Custody</span>
                            </span>
                          )}
                        </td>
                      </tr>
                    );
                  })
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* CLAIMS TAB */}
      {activeTab === 'claims' && (
        <div className="bg-[#0d1424] border border-slate-800/80 rounded-2xl overflow-hidden shadow-xl">
          <div className="p-4 border-b border-slate-800/80 font-bold text-sm text-slate-200 flex items-center justify-between">
            <span>Ownership Claims Queue ({claims.length})</span>
            <span className="text-xs text-slate-400 font-normal">Evidence verification & decision dispatch</span>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs text-slate-300">
              <thead className="bg-[#090e1c] text-slate-400 uppercase text-[10px] tracking-wider border-b border-slate-800">
                <tr>
                  <th className="p-3.5">Target Item</th>
                  <th className="p-3.5">Claimant Profile</th>
                  <th className="p-3.5">Proof Narrative</th>
                  <th className="p-3.5">Evidence Doc</th>
                  <th className="p-3.5">Current Status</th>
                  <th className="p-3.5">Review Notes</th>
                  <th className="p-3.5 text-right">Dispatch Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800/60">
                {claims.length === 0 ? (
                  <tr>
                    <td colSpan="7" className="p-8 text-center text-slate-500">
                      No ownership claims currently submitted.
                    </td>
                  </tr>
                ) : (
                  claims.map((claim) => (
                    <tr key={claim.id} className="hover:bg-slate-800/30 transition">
                      <td className="p-3.5 font-bold text-white max-w-xs truncate">{claim.itemTitle}</td>
                      <td className="p-3.5">
                        <div className="font-semibold text-slate-200">{claim.claimantName}</div>
                        <div className="text-[10px] text-slate-400 font-mono">{claim.claimantEmail}</div>
                        {claim.studentIdNumber && (
                          <div className="text-[10px] text-indigo-400 font-mono mt-0.5">ID: {claim.studentIdNumber}</div>
                        )}
                      </td>
                      <td className="p-3.5 max-w-xs truncate text-slate-300" title={claim.proofDescription}>
                        {claim.proofDescription}
                      </td>
                      <td className="p-3.5">
                        {claim.evidenceImageUrl ? (
                          <button
                            type="button"
                            onClick={() => api.openClaimEvidence(claim.id)}
                            className="text-cyan-400 hover:text-cyan-300 font-medium underline flex items-center gap-1"
                          >
                            <span>Evidence</span>
                            <ExternalLink className="w-3 h-3" />
                          </button>
                        ) : (
                          <span className="text-slate-600">None</span>
                        )}
                      </td>
                      <td className="p-3.5">
                        <div className="flex flex-col gap-1 items-start">
                          <span
                            className={`px-2.5 py-0.5 rounded-md text-[10px] font-bold ${
                              claim.status === 'APPROVED'
                                ? 'bg-emerald-950/80 text-emerald-300 border border-emerald-700'
                                : claim.status === 'REJECTED'
                                ? 'bg-rose-950/80 text-rose-300 border border-rose-700'
                                : 'bg-amber-950/80 text-amber-300 border border-amber-700'
                            }`}
                          >
                            {claim.status}
                          </span>
                          {claim.isDisputed && (
                            <span
                              className="text-[9px] px-1.5 py-0.5 rounded font-semibold bg-rose-950/90 text-rose-300 border border-rose-700/80"
                              title={claim.disputeNotes || "Multiple claims submitted for this item"}
                            >
                              âš ï¸ Disputed Claim
                            </span>
                          )}
                          {claim.status === 'APPROVED' && (
                            <span
                              className={`text-[9px] px-1.5 py-0.5 rounded font-mono ${
                                claim.itemStatus === 'RECOVERED'
                                  ? 'bg-teal-950/80 text-teal-300 border border-teal-800'
                                  : 'bg-amber-950/80 text-amber-300 border border-amber-800 animate-pulse'
                              }`}
                            >
                              {claim.itemStatus === 'RECOVERED' ? 'Handover Complete' : 'Awaiting Handover'}
                            </span>
                          )}
                        </div>
                      </td>
                      <td className="p-3.5 text-slate-400 text-[11px] max-w-xs truncate" title={claim.reviewNotes}>
                        {claim.reviewNotes || 'â€”'}
                      </td>
                      <td className="p-3.5 text-right space-x-1.5 whitespace-nowrap">
                        {claim.status === 'PENDING' ? (
                          <>
                            <button
                              onClick={() => openReviewModal(claim, 'APPROVED')}
                              className="px-2.5 py-1 rounded-lg bg-emerald-600 hover:bg-emerald-500 text-white font-semibold text-[11px] transition shadow-sm"
                              title="Verify ownership proof and approve claim"
                            >
                              Verify & Approve
                            </button>
                            <button
                              onClick={() => openReviewModal(claim, 'REJECTED')}
                              className="px-2.5 py-1 rounded-lg bg-rose-600 hover:bg-rose-500 text-white font-semibold text-[11px] transition shadow-sm"
                              title="Reject claim with verification reason"
                            >
                              Reject
                            </button>
                          </>
                        ) : claim.status === 'APPROVED' && claim.itemStatus !== 'RECOVERED' ? (
                          <button
                            onClick={() => openHandoverModal(claim)}
                            className="px-2.5 py-1 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-white font-semibold text-[11px] transition shadow-sm shadow-indigo-600/30 flex items-center gap-1 inline-flex"
                            title="Verify ID, record acknowledgement, confirm physical handover and mark item RECOVERED"
                          >
                            <CheckCircle className="w-3.5 h-3.5" />
                            <span>Confirm Handover</span>
                          </button>
                        ) : (
                          <span className="text-[10px] text-slate-500 font-mono">
                            {claim.itemStatus === 'RECOVERED' ? 'Recovered âœ“' : 'Closed'}
                          </span>
                        )}
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* USERS TAB */}
      {activeTab === 'users' && (
        <div className="bg-[#0d1424] border border-slate-800/80 rounded-2xl overflow-hidden shadow-xl">
          <div className="p-4 border-b border-slate-800/80 font-bold text-sm text-slate-200 flex items-center justify-between">
            <span>Registered Campus Member Directory ({users.length})</span>
            <span className="text-xs text-slate-400 font-normal">Account authorizations & roles</span>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs text-slate-300">
              <thead className="bg-[#090e1c] text-slate-400 uppercase text-[10px] tracking-wider border-b border-slate-800">
                <tr>
                  <th className="p-3.5">Campus Member</th>
                  <th className="p-3.5">Contact Email</th>
                  <th className="p-3.5">Access Role</th>
                  <th className="p-3.5">Department / Student ID</th>
                  <th className="p-3.5">Status</th>
                  <th className="p-3.5 text-right">Access Controls</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800/60">
                {users.map((u) => (
                  <tr key={u.id} className="hover:bg-slate-800/30 transition">
                    <td className="p-3.5">
                      <div className="font-bold text-white">{u.fullName}</div>
                      <div className="text-[10px] text-slate-400 font-mono">@{u.username}</div>
                    </td>
                    <td className="p-3.5 font-mono text-slate-300">{u.email}</td>
                    <td className="p-3.5">
                      <span
                        className={`px-2.5 py-0.5 rounded-md text-[10px] font-bold ${
                          u.role === 'ROLE_ADMIN'
                            ? 'bg-purple-950/80 text-purple-300 border border-purple-800'
                            : 'bg-indigo-950/80 text-indigo-300 border border-indigo-800'
                        }`}
                      >
                        {u.role === 'ROLE_ADMIN' ? 'ðŸ›¡ï¸ Admin' : 'Student'}
                      </span>
                    </td>
                    <td className="p-3.5">
                      <div>{u.department || 'General Campus'}</div>
                      <div className="text-[10px] text-slate-400 font-mono">{u.studentId || 'N/A'}</div>
                    </td>
                    <td className="p-3.5">
                      <span
                        className={`px-2 py-0.5 rounded-md text-[10px] font-semibold ${
                          u.active ? 'bg-emerald-950/80 text-emerald-400 border border-emerald-800' : 'bg-rose-950/80 text-rose-400 border border-rose-800'
                        }`}
                      >
                        {u.active ? 'Active' : 'Disabled'}
                      </span>
                    </td>
                    <td className="p-3.5 text-right">
                      <button
                        onClick={() => handleToggleUser(u.id)}
                        className={`px-3 py-1 rounded-lg text-[11px] font-semibold transition ${
                          u.active
                            ? 'bg-rose-950/60 text-rose-300 hover:bg-rose-900 border border-rose-800'
                            : 'bg-emerald-950/60 text-emerald-300 hover:bg-emerald-900 border border-emerald-800'
                        }`}
                      >
                        {u.active ? 'Deactivate' : 'Reactivate'}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
      {/* EVIDENCE VERIFICATION REVIEW MODAL */}
      {reviewModalClaim && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/85 backdrop-blur-md animate-in fade-in duration-200">
          <div className="bg-[#0b1120] border border-slate-800 rounded-3xl w-full max-w-xl max-h-[90vh] overflow-y-auto p-6 md:p-8 shadow-2xl relative">
            <button
              onClick={() => setReviewModalClaim(null)}
              className="absolute top-5 right-5 text-slate-400 hover:text-white text-sm font-bold w-8 h-8 rounded-full bg-slate-800/80 hover:bg-slate-700 flex items-center justify-center transition"
            >
              <X className="w-4 h-4" />
            </button>

            <div className="flex items-center gap-2 mb-2">
              <span className={`px-2.5 py-0.5 rounded text-[10px] font-bold uppercase tracking-wider ${
                reviewAction === 'APPROVED'
                  ? 'bg-emerald-500/10 text-emerald-400 border border-emerald-500/30'
                  : 'bg-rose-500/10 text-rose-400 border border-rose-500/30'
              }`}>
                {reviewAction === 'APPROVED' ? 'Evidence Verification & Approval' : 'Claim Review Rejection'}
              </span>
              <span className="text-[11px] text-slate-500 font-mono">Claim #{reviewModalClaim.id}</span>
            </div>

            <h3 className="text-xl font-extrabold text-white tracking-tight mb-1">
              Verify Ownership Evidence
            </h3>
            <p className="text-xs text-slate-400 mb-4">
              Item: <span className="text-slate-200 font-semibold">{reviewModalClaim.itemTitle}</span> â€¢ Claimant: <span className="text-slate-200 font-semibold">{reviewModalClaim.claimantName}</span> ({reviewModalClaim.claimantEmail})
            </p>

            {reviewError && (
              <div className="mb-4 p-3 rounded-xl bg-rose-500/10 border border-rose-500/30 text-rose-400 text-xs flex items-start gap-2.5">
                <AlertCircle className="w-4 h-4 shrink-0 mt-0.5" />
                <span className="leading-relaxed">{reviewError}</span>
              </div>
            )}

            {/* Ownership Evidence Details */}
            <div className="space-y-3 mb-5">
              <div className="p-3.5 rounded-xl bg-slate-900/80 border border-slate-800">
                <span className="text-[10px] font-bold text-slate-400 uppercase tracking-wider block mb-1">
                  Claimant Proof Narrative
                </span>
                <p className="text-xs text-slate-200 leading-relaxed whitespace-pre-wrap">
                  {reviewModalClaim.proofDescription || 'No narrative provided.'}
                </p>
                {(!reviewModalClaim.proofDescription || reviewModalClaim.proofDescription.trim().length < 10) && (
                  <span className="inline-block mt-2 text-[10px] text-amber-400 bg-amber-950/40 border border-amber-800/60 px-2 py-0.5 rounded">
                    âš ï¸ Very brief narrative provided
                  </span>
                )}
              </div>

              <div className="p-3.5 rounded-xl bg-slate-900/80 border border-slate-800 flex items-center justify-between">
                <div>
                  <span className="text-[10px] font-bold text-slate-400 uppercase tracking-wider block">
                    Documentary Evidence
                  </span>
                  <span className="text-xs text-slate-300">
                    {reviewModalClaim.evidenceImageUrl ? 'File / Image proof attached' : 'No documentary image attached'}
                  </span>
                </div>
                {reviewModalClaim.evidenceImageUrl && (
                  <button
                    type="button"
                    onClick={() => api.openClaimEvidence(reviewModalClaim.id)}
                    className="py-1.5 px-3 rounded-lg bg-cyan-950/80 border border-cyan-800 text-cyan-300 hover:text-white text-xs font-semibold flex items-center gap-1.5 transition"
                  >
                    <Eye className="w-3.5 h-3.5" />
                    <span>View Evidence</span>
                    <ExternalLink className="w-3 h-3" />
                  </button>
                )}
              </div>
            </div>

            {/* Evidence Evaluation Note */}
            {(!reviewModalClaim.proofDescription || reviewModalClaim.proofDescription.trim().length < 10) && !reviewModalClaim.evidenceImageUrl && reviewAction === 'APPROVED' && (
              <div className="mb-4 p-3 rounded-xl bg-amber-500/10 border border-amber-500/30 text-amber-300 text-xs leading-relaxed">
                <span className="font-bold block mb-0.5">Insufficient Evidence Notice:</span>
                This claim has insufficient proof narrative and no evidence attachment. It cannot be approved until the student provides verifiable proof. You may keep the claim <strong>PENDING</strong> or reject it.
              </div>
            )}

            <form onSubmit={submitReviewClaim} className="space-y-4">
              <div>
                <label className="block text-xs font-bold text-slate-300 uppercase tracking-wider mb-1.5">
                  Official Verification Notes <span className="text-rose-400">*</span>
                </label>
                <textarea
                  rows="3"
                  value={verificationNotes}
                  onChange={(e) => setVerificationNotes(e.target.value)}
                  placeholder="Record verification findings (e.g. serial number checked, receipt verified, or insufficient proof details)..."
                  className="w-full px-3.5 py-2.5 rounded-xl bg-slate-900 border border-slate-800 text-slate-200 text-xs focus:outline-none focus:border-indigo-500 transition leading-relaxed resize-none"
                  required
                />
                <span className="text-[10px] text-slate-500 block mt-1">
                  Required by campus governance audit standards.
                </span>
              </div>

              <div className="flex flex-wrap items-center justify-between gap-3 pt-3 border-t border-slate-800">
                <button
                  type="button"
                  onClick={() => {
                    handleKeepPending(reviewModalClaim);
                    setReviewModalClaim(null);
                  }}
                  className="py-2 px-3.5 rounded-xl bg-slate-800/80 hover:bg-slate-700 text-amber-300 text-xs font-semibold transition"
                >
                  Keep PENDING (Insufficient Evidence)
                </button>

                <div className="flex items-center gap-2">
                  <button
                    type="button"
                    onClick={() => setReviewModalClaim(null)}
                    disabled={reviewSubmitting}
                    className="py-2 px-3.5 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300 text-xs font-semibold transition"
                  >
                    Cancel
                  </button>
                  <button
                    type="submit"
                    disabled={reviewSubmitting}
                    className={`py-2 px-4 rounded-xl text-white text-xs font-semibold shadow-md flex items-center gap-1.5 transition disabled:opacity-50 ${
                      reviewAction === 'APPROVED'
                        ? 'bg-emerald-600 hover:bg-emerald-500 shadow-emerald-600/25'
                        : 'bg-rose-600 hover:bg-rose-500 shadow-rose-600/25'
                    }`}
                  >
                    {reviewAction === 'APPROVED' ? <CheckCircle className="w-3.5 h-3.5" /> : <XCircle className="w-3.5 h-3.5" />}
                    <span>{reviewSubmitting ? 'Submitting...' : reviewAction === 'APPROVED' ? 'Confirm Approval' : 'Confirm Rejection'}</span>
                  </button>
                </div>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* PHYSICAL HANDOVER & COLLECTION ACKNOWLEDGEMENT MODAL */}
      {handoverModalClaim && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/85 backdrop-blur-md animate-in fade-in duration-200">
          <div className="bg-[#0b1120] border border-slate-800 rounded-3xl w-full max-w-xl max-h-[90vh] overflow-y-auto p-6 md:p-8 shadow-2xl relative">
            <button
              onClick={() => setHandoverModalClaim(null)}
              className="absolute top-5 right-5 text-slate-400 hover:text-slate-200 text-sm font-bold w-8 h-8 rounded-full bg-slate-800/80 hover:bg-slate-700 flex items-center justify-center transition"
            >
              <X className="w-4 h-4" />
            </button>

            <div className="flex items-center gap-2 mb-2">
              <div className="p-2 rounded-xl bg-indigo-500/15 border border-indigo-500/30">
                <CheckCircle className="w-6 h-6 text-indigo-400" />
              </div>
              <div>
                <h3 className="text-lg font-bold text-white tracking-tight">Physical Handover & Collection</h3>
                <p className="text-xs text-slate-400">Record identity match, student acknowledgement, and transfer custody</p>
              </div>
            </div>

            {handoverError && (
              <div className="my-3 p-3 rounded-xl bg-rose-500/10 border border-rose-500/30 text-rose-400 text-xs flex items-center gap-2">
                <AlertCircle className="w-4 h-4 shrink-0" />
                <span>{handoverError}</span>
              </div>
            )}

            <div className="my-4 p-3.5 rounded-xl bg-slate-900/90 border border-slate-800 text-xs text-slate-300 space-y-1">
              <div>Handing over: <strong className="text-white">"{handoverModalClaim.itemTitle}"</strong></div>
              <div>Claimant: <strong className="text-indigo-300">{handoverModalClaim.claimantName}</strong> ({handoverModalClaim.claimantEmail})</div>
            </div>

            <form onSubmit={submitHandover} className="space-y-4">
              <div>
                <label className="block text-xs font-bold text-slate-300 uppercase tracking-wider mb-1.5">
                  Verified Student ID Card Number *
                </label>
                <input
                  type="text"
                  required
                  value={handoverStudentId}
                  onChange={(e) => setHandoverStudentId(e.target.value)}
                  placeholder="e.g. STU-2024-8841"
                  className="w-full px-3.5 py-2.5 rounded-xl bg-slate-900 border border-slate-800 text-slate-200 text-xs focus:outline-none focus:border-indigo-500 transition"
                />
              </div>

              <div className="p-3.5 rounded-xl bg-slate-900/60 border border-slate-800 flex items-start gap-3">
                <input
                  type="checkbox"
                  id="verifyIdCheck"
                  checked={handoverVerifiedId}
                  onChange={(e) => setHandoverVerifiedId(e.target.checked)}
                  className="mt-0.5 rounded border-slate-700 text-indigo-600 focus:ring-indigo-500"
                />
                <label htmlFor="verifyIdCheck" className="text-xs text-slate-300 cursor-pointer">
                  <span className="font-semibold text-white block">Identity Physically Verified</span>
                  I confirm that I have inspected the student's official university photo ID and verified that their identity matches the registered claimant.
                </label>
              </div>

              <div>
                <label className="block text-xs font-bold text-slate-300 uppercase tracking-wider mb-1.5">
                  Claimant Collection Acknowledgement *
                </label>
                <textarea
                  rows="2"
                  required
                  value={handoverAcknowledgment}
                  onChange={(e) => setHandoverAcknowledgment(e.target.value)}
                  placeholder="Student collection statement / signature acknowledgment..."
                  className="w-full px-3.5 py-2.5 rounded-xl bg-slate-900 border border-slate-800 text-slate-200 text-xs focus:outline-none focus:border-indigo-500 transition leading-relaxed resize-none"
                />
              </div>

              <div>
                <label className="block text-xs font-bold text-slate-300 uppercase tracking-wider mb-1.5">
                  Handover & Custody Notes
                </label>
                <input
                  type="text"
                  value={handoverNotes}
                  onChange={(e) => setHandoverNotes(e.target.value)}
                  placeholder="Additional notes (e.g. Security Office Desk 1, item condition intact)"
                  className="w-full px-3.5 py-2.5 rounded-xl bg-slate-900 border border-slate-800 text-slate-200 text-xs focus:outline-none focus:border-indigo-500 transition"
                />
              </div>

              <div className="p-3 rounded-xl bg-emerald-500/10 border border-emerald-500/20 text-emerald-300 text-[11px] leading-relaxed">
                â„¹ï¸ Confirming handover will permanently transfer custody, update the audit trail, and mark the item report officially as <strong>RECOVERED</strong>.
              </div>

              <div className="flex items-center justify-end gap-3 pt-3 border-t border-slate-800">
                <button
                  type="button"
                  onClick={() => setHandoverModalClaim(null)}
                  disabled={handoverSubmitting}
                  className="py-2 px-3.5 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300 text-xs font-semibold transition"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={handoverSubmitting || !handoverVerifiedId}
                  className="py-2.5 px-4 rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white text-xs font-semibold shadow-md shadow-indigo-600/30 flex items-center gap-1.5 transition disabled:opacity-50"
                >
                  <CheckCircle className="w-4 h-4" />
                  <span>{handoverSubmitting ? 'Transferring Custody...' : 'Authorize & Mark Recovered'}</span>
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* ADMIN RECEIVE ITEM MODAL */}
      {receiveModalItem && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/85 backdrop-blur-md animate-in fade-in duration-200">
          <div className="bg-[#0b1120] border border-amber-500/30 rounded-3xl w-full max-w-lg p-6 md:p-8 shadow-2xl relative text-left">
            <button
              onClick={() => setReceiveModalItem(null)}
              className="absolute top-5 right-5 text-slate-400 hover:text-slate-200 text-sm font-bold w-8 h-8 rounded-full bg-slate-800/80 hover:bg-slate-700 flex items-center justify-center transition"
            >
              <X className="w-4 h-4" />
            </button>

            <div className="flex items-center gap-2 mb-2 text-amber-400">
              <div className="p-2 rounded-xl bg-amber-500/15 border border-amber-500/30">
                <ShieldCheck className="w-6 h-6 text-amber-400" />
              </div>
              <div>
                <h3 className="text-lg font-bold text-white tracking-tight">Admin Intake: Receive Found Item</h3>
                <p className="text-xs text-slate-400">Confirm physical possession and transfer to secure custody</p>
              </div>
            </div>

            {intakeError && (
              <div className="my-3 p-3 rounded-xl bg-rose-500/10 border border-rose-500/30 text-rose-400 text-xs flex items-center gap-2">
                <AlertCircle className="w-4 h-4 shrink-0" />
                <span>{intakeError}</span>
              </div>
            )}

            <div className="my-3 p-3.5 rounded-xl bg-slate-900/90 border border-slate-800 text-xs text-slate-300">
              Receiving item: <strong className="text-white">"{receiveModalItem.title}"</strong> (#{receiveModalItem.id})
              <div className="text-[11px] text-slate-400 mt-0.5">Found at {receiveModalItem.location} â€¢ Reported by {receiveModalItem.reporterName}</div>
            </div>

            <form onSubmit={submitReceive} className="space-y-3.5 mt-3">
              <div>
                <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1">
                  Received From (Student / Staff Finder) *
                </label>
                <input
                  type="text"
                  required
                  value={intakeReceivedFrom}
                  onChange={(e) => setIntakeReceivedFrom(e.target.value)}
                  placeholder="e.g. Jane Doe (Student ID) or Library Desk"
                  className="w-full px-3.5 py-2.5 rounded-xl bg-slate-900 border border-slate-800 text-slate-200 text-xs focus:outline-none focus:border-amber-500 transition"
                />
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1">
                    Physical Condition *
                  </label>
                  <select
                    value={intakeCondition}
                    onChange={(e) => setIntakeCondition(e.target.value)}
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
                    Storage Location *
                  </label>
                  <input
                    type="text"
                    required
                    value={intakeStorage}
                    onChange={(e) => setIntakeStorage(e.target.value)}
                    placeholder="e.g. Security Vault Locker 3A"
                    className="w-full px-3.5 py-2.5 rounded-xl bg-slate-900 border border-slate-800 text-slate-200 text-xs focus:outline-none focus:border-amber-500 transition"
                  />
                </div>
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1">
                  Intake Audit Notes
                </label>
                <textarea
                  rows="2"
                  value={intakeNotes}
                  onChange={(e) => setIntakeNotes(e.target.value)}
                  placeholder="Additional inspection details..."
                  className="w-full px-3.5 py-2.5 rounded-xl bg-slate-900 border border-slate-800 text-slate-200 text-xs focus:outline-none focus:border-amber-500 transition leading-relaxed resize-none"
                />
              </div>

              <div className="p-3 rounded-xl bg-amber-500/10 border border-amber-500/20 text-amber-300 text-[11px] leading-relaxed">
                â„¹ï¸ Physical intake sets <strong>custodyStatus = IN_STORAGE</strong>, records your admin ID and timestamp in the audit trail, and <strong>enables students to submit ownership claims</strong>.
              </div>

              <div className="flex items-center justify-end gap-2.5 pt-3 border-t border-slate-800">
                <button
                  type="button"
                  disabled={intakeSubmitting}
                  onClick={() => setReceiveModalItem(null)}
                  className="py-2 px-4 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300 text-xs font-semibold transition disabled:opacity-50"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={intakeSubmitting}
                  className="py-2.5 px-4 rounded-xl bg-gradient-to-r from-amber-600 to-orange-600 hover:from-amber-500 hover:to-orange-500 text-white text-xs font-semibold shadow-lg shadow-amber-600/30 flex items-center gap-1.5 transition disabled:opacity-50"
                >
                  <ShieldCheck className="w-4 h-4" />
                  <span>{intakeSubmitting ? 'Recording Intake...' : 'Confirm Receipt & Allow Claims'}</span>
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
