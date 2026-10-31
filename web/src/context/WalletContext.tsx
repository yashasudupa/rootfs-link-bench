import React, { createContext, useContext, useState } from 'react';
import { Coupon, PartnerOffer } from '../types';

import { rewardsApi } from '../api/rewardsApi';

interface WalletContextType {
  balancePoints: number;
  addPoints: (pts: number) => void;
  canRedeem: (cost: number) => boolean;
  redeemOffer: (offerId: string, title: string, terms: string, cost: number) => Promise<Coupon | null>;
  coupons: Coupon[];
  markCouponUsed: (id: string) => void;
}

const WalletContext = createContext<WalletContextType | undefined>(undefined);

export const WalletProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [balancePoints, setBalancePoints] = useState<number>(() => {
    const saved = localStorage.getItem('urbansetu_karma_balance');
    return saved ? parseInt(saved, 10) : 135;
  });

  React.useEffect(() => {
    rewardsApi.getCatalogue('kiran_citizen').then((data) => {
      if (data && typeof data.user_points === 'number') {
        setBalancePoints(data.user_points);
        localStorage.setItem('urbansetu_karma_balance', data.user_points.toString());
      }
    }).catch(() => {});
  }, []);

  React.useEffect(() => {
    const syncBalance = () => {
      const saved = localStorage.getItem('urbansetu_karma_balance');
      if (saved) {
        setBalancePoints(parseInt(saved, 10));
      }
    };
    window.addEventListener('storage', syncBalance);
    window.addEventListener('urbansetu_karma_earned', syncBalance);
    return () => {
      window.removeEventListener('storage', syncBalance);
      window.removeEventListener('urbansetu_karma_earned', syncBalance);
    };
  }, []);

  const [coupons, setCoupons] = useState<Coupon[]>(() => {
    const saved = localStorage.getItem('urbansetu_coupons');
    return saved ? JSON.parse(saved) : [
      {
        id: 'c-init',
        code: 'URBAN-BESCOM-4921',
        title: '₹30 Bill Credit',
        terms: 'Valid on electricity bill payment of BESCOM consumer account.',
      }
    ];
  });

  const addPoints = (pts: number) => {
    setBalancePoints((prev) => {
      const next = prev + pts;
      localStorage.setItem('urbansetu_karma_balance', next.toString());
      return next;
    });
  };

  const canRedeem = (cost: number) => balancePoints >= cost;

  const redeemOffer = async (offerId: string, title: string, terms: string, cost: number): Promise<Coupon | null> => {
    if (!canRedeem(cost)) return null;

    let generatedCode = `URBAN-${offerId.toUpperCase()}-${Math.floor(1000 + Math.random() * 9000)}`;

    try {
      const backendRes = await rewardsApi.redeemReward('kiran_citizen', offerId);
      if (backendRes && backendRes.code) {
        generatedCode = backendRes.code;
      }
    } catch {
      // local fallback code already generated
    }

    setBalancePoints((prev) => {
      const next = Math.max(0, prev - cost);
      localStorage.setItem('urbansetu_karma_balance', next.toString());
      return next;
    });

    const newCoupon: Coupon = {
      id: 'coupon-' + Date.now(),
      code: generatedCode,
      title,
      terms,
    };

    setCoupons((prev) => {
      const next = [newCoupon, ...prev];
      localStorage.setItem('urbansetu_coupons', JSON.stringify(next));
      return next;
    });

    return newCoupon;
  };

  const markCouponUsed = (id: string) => {
    setCoupons((prev) => {
      const next = prev.filter((c) => c.id !== id);
      localStorage.setItem('urbansetu_coupons', JSON.stringify(next));
      return next;
    });
  };

  return (
    <WalletContext.Provider
      value={{
        balancePoints,
        addPoints,
        canRedeem,
        redeemOffer,
        coupons,
        markCouponUsed,
      }}
    >
      {children}
    </WalletContext.Provider>
  );
};

export const useWallet = () => {
  const context = useContext(WalletContext);
  if (!context) {
    throw new Error('useWallet must be used within a WalletProvider');
  }
  return context;
};
