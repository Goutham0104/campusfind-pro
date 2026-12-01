import React, { useEffect, useState } from 'react';
import { api } from '../services/api';
import { ClipboardList, Clock, CheckCircle2, XCircle, AlertCircle, FileText, ChevronRight } from 'lucide-react';

export const MyClaimsView = () => {
  const [claims, setClaims] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchClaims = async () => {
      try {
        setLoading(true);
        const data = await api.getMyClaims();
        setClaims(data);
      } catch (err) {
        console.error(err);
      } finally {
        setLoading(false);
      }
    };
    fetchClaims();
  }, []);

  return (
    <div className="space-y-5 max-w-4xl mx-auto">
      <div className="pb-4 border-b border-slate-800">
        <h2 className="text-xl sm:text-2xl font-bold text-white flex items-center gap-2.5 tracking-tight">
          <div className="p-1.5 rounded-lg bg-amber-500/10 border border-amber-500/20">
            <ClipboardList className="w-5 h-5 text-amber-400" />
          </div>
          My Verification Claims
        </h2>
        <p className="text-xs text-slate-400 mt-1">
          Review evidence statuses, reviewer verification notes, and pickup authorizations
        </p>
      </div>

      {loading ? (
        <div className="py-20 flex flex-col items-center justify-center text-slate-400 gap-3">
          <div className="w-8 h-8 border-2 border-amber-500 border-t-transparent rounded-full animate-spin"></div>
          <span className="text-xs">Loading ownership claims...</span>
        </div>
      ) : claims.length === 0 ? (
        <div className="py-16 text-center text-slate-500 border border-dashed border-slate-800/80 rounded-3xl p-8 bg-slate-900/30">
          <ClipboardList className="w-10 h-10 text-slate-700 mx-auto mb-2.5" />
          <p className="text-sm font-semibold text-slate-300">No ownership claims recorded</p>
          <p className="text-xs text-slate-500 mt-1 max-w-sm mx-auto">
            When you see a found item in the database that belongs to you, submit a claim with unique proof of ownership.
          </p>
        </div>
      ) : (
        <div className="space-y-3.5">
          {claims.map((claim) => (
            <div
              key={claim.id}
              className="bg-[#0d1424] border border-slate-800/80 rounded-2xl p-5 flex flex-col md:flex-row justify-between gap-4 transition hover:border-slate-700"
            >
              <div className="flex-1 min-w-0">
                <div className="flex flex-wrap items-center gap-2 mb-2">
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
                  {claim.status === 'APPROVED' && (
                    <span
                      className={`px-2 py-0.5 rounded-md text-[10px] font-semibold border ${
                        claim.itemStatus === 'RECOVERED'
                          ? 'bg-teal-950/80 text-teal-300 border-teal-700'
                          : 'bg-amber-950/80 text-amber-300 border-amber-700 animate-pulse'
                      }`}
                    >
                      {claim.itemStatus === 'RECOVERED' ? 'Handover Completed âœ“' : 'Awaiting Physical Handover'}
                    </span>
                  )}
                  <span className="text-[11px] text-indigo-400 font-medium">Category: {claim.itemCategory}</span>
                  <span className="text-[11px] text-slate-500 font-mono">Claim #{claim.id}</span>
                </div>

                <h3 className="font-bold text-white text-base tracking-tight truncate">{claim.itemTitle}</h3>

                <div className="mt-3 text-xs text-slate-300 bg-slate-900/80 p-3.5 rounded-xl border border-slate-800/90 leading-relaxed">
                  <span className="font-semibold text-slate-400 block mb-1 uppercase tracking-wider text-[10px]">
                    Submitted Proof
                  </span>
                  {claim.proofDescription}
                </div>

                {claim.reviewNotes && (
                  <div className="mt-2.5 text-xs p-3.5 rounded-xl bg-indigo-950/40 border border-indigo-900/60 text-indigo-200">
                    <span className="font-semibold block mb-1 uppercase tracking-wider text-[10px] text-indigo-300">
                      Official Reviewer Feedback
                    </span>
                    {claim.reviewNotes}
                  </div>
                )}
              </div>

              <div className="text-left md:text-right text-[11px] text-slate-500 shrink-0 font-mono">
                Filed on {new Date(claim.createdAt).toLocaleDateString()}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
