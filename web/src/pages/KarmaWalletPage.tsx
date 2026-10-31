import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  ChevronLeft,
  Award,
  Shield,
  Train,
  ShoppingBag,
  HeartPulse,
  Zap,
  ArrowRight,
  Check,
  Share2,
  X,
  Sparkles
} from 'lucide-react';
import confetti from 'canvas-confetti';
import { useLanguage } from '../context/LanguageContext';
import { useWallet } from '../context/WalletContext';
import { Coupon, PartnerOffer } from '../types';

const OFFERS: PartnerOffer[] = [
  {
    id: 'metro',
    brandName: 'NAMMA METRO',
    offerTitle: '2 Free Commute Rides',
    costPoints: 50,
    iconName: 'metro',
  },
  {
    id: 'bigbasket',
    brandName: 'BIGBASKET',
    offerTitle: '₹50 Grocery Voucher',
    costPoints: 30,
    iconName: 'grocery',
  },
  {
    id: 'medplus',
    brandName: 'MEDPLUS PHARMACY',
    offerTitle: '10% Off Medicine Pass',
    costPoints: 40,
    iconName: 'health',
  },
  {
    id: 'bescom',
    brandName: 'BESCOM UTILITY',
    offerTitle: '₹30 Electricity Bill Credit',
    costPoints: 30,
    iconName: 'power',
  },
];

import { rewardsApi } from '../api/rewardsApi';

export const KarmaWalletPage: React.FC = () => {
  const navigate = useNavigate();
  const { strings } = useLanguage();
  const { balancePoints, canRedeem, redeemOffer, coupons, markCouponUsed } = useWallet();

  const [offersList, setOffersList] = useState<PartnerOffer[]>(OFFERS);
  const [activeCouponModal, setActiveCouponModal] = useState<Coupon | null>(null);

  React.useEffect(() => {
    rewardsApi.getCatalogue('kiran_citizen').then((data) => {
      if (data && Array.isArray(data.catalogue) && data.catalogue.length > 0) {
        const liveOffers: PartnerOffer[] = data.catalogue.map((c: any) => ({
          id: c.id || c.reward_id,
          brandName: c.name.split(' ')[0].toUpperCase() || 'PARTNER',
          offerTitle: c.name,
          costPoints: c.cost || c.points_required || 30,
          iconName: c.category || 'grocery',
        }));
        setOffersList(liveOffers);
      }
    }).catch(() => {});
  }, []);

  const handleRedeem = async (offer: PartnerOffer) => {
    if (!canRedeem(offer.costPoints)) {
      alert(`Insufficient Karma Points! You need ${offer.costPoints} points for this offer.`);
      return;
    }

    const coupon = await redeemOffer(
      offer.id,
      offer.offerTitle,
      `Valid at all official ${offer.brandName} partner outlets across Bengaluru.`,
      offer.costPoints
    );

    if (coupon) {
      try {
        confetti({
          particleCount: 60,
          spread: 70,
          origin: { y: 0.6 },
          colors: ['#0D9488', '#F59E0B', '#10B981'],
        });
      } catch {}
      setActiveCouponModal(coupon);
    }
  };

  const handleShareCoupon = (coupon: Coupon) => {
    if (navigator.share) {
      navigator.share({
        title: `UrbanSetu Partner Coupon: ${coupon.title}`,
        text: `Here is my UrbanSetu coupon code: ${coupon.code}`,
      }).catch(() => {});
    } else {
      navigator.clipboard.writeText(coupon.code);
      alert(`Coupon code ${coupon.code} copied to clipboard!`);
    }
  };

  const renderOfferIcon = (iconName: string) => {
    switch (iconName) {
      case 'metro': return <Train className="w-5 h-5 text-purple-600" />;
      case 'grocery': return <ShoppingBag className="w-5 h-5 text-emerald-600" />;
      case 'health': return <HeartPulse className="w-5 h-5 text-rose-600" />;
      case 'power': return <Zap className="w-5 h-5 text-amber-600" />;
      default: return <Award className="w-5 h-5 text-urbanTeal" />;
    }
  };

  return (
    <div className="min-h-screen bg-urbanSurface flex flex-col pb-24 max-w-lg mx-auto">
      {/* Top Header */}
      <header className="bg-white border-b border-urbanBorder px-4 py-3 flex items-center justify-between sticky top-0 z-30 shadow-sm">
        <div className="flex items-center gap-3">
          <button
            onClick={() => navigate('/')}
            className="w-9 h-9 rounded-full bg-urbanSurface border border-urbanBorder flex items-center justify-center text-urbanNavy hover:bg-slate-100 transition-colors"
          >
            <ChevronLeft className="w-5 h-5" />
          </button>
          <h1 className="text-base font-serif font-bold text-urbanNavy">{strings.walletTitle}</h1>
        </div>

        <span className="text-xs font-bold text-urbanTeal uppercase tracking-wider">
          Ledger · BLR
        </span>
      </header>

      {/* Main Content */}
      <div className="p-4 space-y-4 flex-1">
        {/* Dark Navy Balance Card */}
        <div className="p-5 rounded-3xl bg-urbanNavy text-white shadow-xl shadow-urbanNavy/20 border border-urbanNavySurface space-y-4 relative overflow-hidden">
          <div className="absolute top-0 right-0 -mr-12 -mt-12 w-48 h-48 rounded-full bg-urbanTeal/10 blur-2xl pointer-events-none" />

          {/* Tier Badge */}
          <div className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-slate-800 border border-slate-700 text-slate-300 text-[10px] font-bold uppercase tracking-wider">
            <Shield className="w-3.5 h-3.5 text-urbanTeal" />
            <span>SILVER CITIZEN TIER</span>
          </div>

          <div>
            <div className="text-[10px] font-bold text-slate-400 uppercase tracking-wider">
              TOTAL KARMA BALANCE
            </div>
            <div className="mt-1 flex items-baseline gap-2">
              <span className="text-4xl font-serif font-bold text-white tracking-tight">
                {balancePoints.toLocaleString()}
              </span>
              <span className="text-xs font-extrabold text-urbanTeal tracking-wider uppercase">
                POINTS
              </span>
            </div>
          </div>

          <div className="pt-2 flex items-center gap-2">
            <button
              onClick={() => navigate('/report')}
              className="flex-1 py-2.5 rounded-full bg-urbanTeal hover:bg-urbanTealDark text-white text-xs font-semibold flex items-center justify-center gap-1.5 transition-colors shadow-sm"
            >
              <Award className="w-3.5 h-3.5" />
              <span>Report Civic Issue</span>
            </button>

            <button
              onClick={() => navigate('/verify-resolution')}
              className="flex-1 py-2.5 rounded-full bg-white/10 hover:bg-white/20 text-white text-xs font-semibold flex items-center justify-center gap-1.5 transition-colors"
            >
              <span>Audit Repair (+20)</span>
            </button>
          </div>
        </div>

        {/* Active Unlocked Coupons Section if any */}
        {coupons.length > 0 && (
          <div className="space-y-2">
            <h3 className="text-xs font-bold uppercase tracking-wider text-slate-400">
              Active Unlocked Coupons ({coupons.length})
            </h3>
            <div className="space-y-2">
              {coupons.map((c) => (
                <div
                  key={c.id}
                  onClick={() => setActiveCouponModal(c)}
                  className="p-3.5 rounded-2xl bg-white border border-urbanTeal/40 shadow-sm flex items-center justify-between cursor-pointer hover:border-urbanTeal transition-colors"
                >
                  <div>
                    <div className="text-xs font-bold text-urbanNavy">{c.title}</div>
                    <div className="text-[10px] font-mono text-urbanTealDark font-semibold">{c.code}</div>
                  </div>
                  <button className="px-3 py-1 rounded-full bg-urbanTealLight text-urbanTealDark text-[10px] font-bold uppercase">
                    View
                  </button>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Partner Perks & Offers Catalogue */}
        <div className="space-y-2.5">
          <h3 className="text-xs font-bold uppercase tracking-wider text-slate-400">
            {strings.partnerRewards}
          </h3>

          <div className="space-y-2.5">
            {offersList.map((offer) => {
              const affordable = canRedeem(offer.costPoints);

              return (
                <div
                  key={offer.id}
                  className="p-4 rounded-2xl bg-white border border-urbanBorder shadow-sm flex items-center justify-between gap-3 hover:border-slate-300 transition-colors"
                >
                  <div className="flex items-center gap-3">
                    <div className="w-11 h-11 rounded-2xl bg-urbanSurface border border-urbanBorder flex items-center justify-center shrink-0">
                      {renderOfferIcon(offer.iconName)}
                    </div>
                    <div>
                      <div className="text-[10px] font-bold text-slate-400 uppercase tracking-wider">
                        {offer.brandName}
                      </div>
                      <div className="text-xs sm:text-sm font-bold text-urbanNavy">{offer.offerTitle}</div>
                      <div className="text-[10px] font-bold text-urbanTeal mt-0.5">
                        Cost: {offer.costPoints} Karma Pts
                      </div>
                    </div>
                  </div>

                  <button
                    onClick={() => handleRedeem(offer)}
                    disabled={!affordable}
                    className={`px-4 py-2 rounded-full text-xs font-semibold shrink-0 transition-all active:scale-95 ${
                      affordable
                        ? 'bg-urbanNavy hover:bg-urbanNavySurface text-white shadow-sm'
                        : 'bg-slate-100 text-slate-400 cursor-not-allowed'
                    }`}
                  >
                    Redeem
                  </button>
                </div>
              );
            })}
          </div>
        </div>
      </div>

      {/* Coupon Details Modal (matching Android CouponDialog.kt) */}
      {activeCouponModal && (
        <div className="fixed inset-0 z-50 bg-black/60 backdrop-blur-sm flex items-center justify-center p-4 animate-fade-in">
          <div className="w-full max-w-sm bg-white rounded-3xl p-5 shadow-2xl border border-urbanBorder space-y-4 animate-scale-up text-center">
            <div className="flex justify-between items-center pb-2 border-b border-slate-100">
              <span className="text-xs font-bold uppercase tracking-wider text-urbanTeal">Your Coupon Voucher</span>
              <button onClick={() => setActiveCouponModal(null)} className="text-slate-400 hover:text-slate-700">
                <X className="w-5 h-5" />
              </button>
            </div>

            {/* Code Box */}
            <div className="p-4 rounded-2xl bg-urbanSurface border-2 border-dashed border-urbanTeal/50 space-y-1">
              <span className="text-[10px] font-bold text-slate-400 uppercase">Redemption Code</span>
              <div className="text-xl font-mono font-extrabold text-urbanNavy tracking-wider select-all">
                {activeCouponModal.code}
              </div>
            </div>

            <div className="text-left space-y-1">
              <h4 className="text-sm font-bold text-urbanNavy">{activeCouponModal.title}</h4>
              <p className="text-xs text-slate-600">{activeCouponModal.terms}</p>
            </div>

            <div className="pt-2 flex items-center gap-2">
              <button
                onClick={() => handleShareCoupon(activeCouponModal)}
                className="flex-1 h-11 rounded-full bg-urbanNavy hover:bg-urbanNavySurface text-white text-xs font-semibold flex items-center justify-center gap-2 shadow-sm transition-colors"
              >
                <Share2 className="w-4 h-4" />
                <span>Share Code</span>
              </button>

              <button
                onClick={() => {
                  markCouponUsed(activeCouponModal.id);
                  setActiveCouponModal(null);
                }}
                className="flex-1 h-11 rounded-full bg-white hover:bg-slate-50 text-slate-700 border border-urbanBorder text-xs font-semibold transition-colors"
              >
                Mark Used
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
