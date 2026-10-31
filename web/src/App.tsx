import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { LanguageProvider } from './context/LanguageContext';
import { UserProfileProvider } from './context/UserProfileContext';
import { WalletProvider } from './context/WalletContext';
import { GrievanceProvider } from './context/GrievanceContext';
import { FlagSyncProvider } from './context/FlagSyncContext';

import { MainLayout } from './components/layout/MainLayout';
import { SplashPage } from './pages/SplashPage';
import { LanguagePage } from './pages/LanguagePage';
import { PortalSelectionPage } from './pages/PortalSelectionPage';
import { HomePage } from './pages/HomePage';
import { ExplorePage } from './pages/ExplorePage';
import { AIChatPage } from './pages/AIChatPage';
import { ReportHazardPage } from './pages/ReportHazardPage';
import { TrackingPage } from './pages/TrackingPage';
import { VerifyResolutionPage } from './pages/VerifyResolutionPage';
import { WelfarePage } from './pages/WelfarePage';
import { KarmaWalletPage } from './pages/KarmaWalletPage';
import { BrandsPage } from './pages/BrandsPage';
import { ProfilePage } from './pages/ProfilePage';
import { PetitionsPage } from './pages/PetitionsPage';
import { HotspotsPage } from './pages/HotspotsPage';
import { SurveyPage } from './pages/SurveyPage';

export function App() {
  return (
    <LanguageProvider>
      <UserProfileProvider>
        <WalletProvider>
          <GrievanceProvider>
            <FlagSyncProvider>
              <BrowserRouter>
                <Routes>
                  {/* Onboarding Routes */}
                  <Route path="/splash" element={<SplashPage />} />
                  <Route path="/language" element={<LanguagePage />} />
                  <Route
                    path="/portal-select"
                    element={
                      <PortalSelectionPage
                        onSelectRole={() => {
                          window.location.href = '/';
                        }}
                      />
                    }
                  />

                  {/* Main App Routes wrapped in MainLayout */}
                  <Route element={<MainLayout />}>
                    <Route path="/" element={<HomePage />} />
                    <Route path="/home" element={<Navigate to="/" replace />} />
                    <Route path="/explore" element={<ExplorePage />} />
                    <Route path="/chat" element={<AIChatPage />} />
                    <Route path="/report" element={<ReportHazardPage />} />
                    <Route path="/track" element={<TrackingPage />} />
                    <Route path="/verify-resolution/:id?" element={<VerifyResolutionPage />} />
                    <Route path="/welfare" element={<WelfarePage />} />
                    <Route path="/wallet" element={<KarmaWalletPage />} />
                    <Route path="/brands" element={<BrandsPage />} />
                    <Route path="/profile" element={<ProfilePage />} />
                    <Route path="/petitions" element={<PetitionsPage />} />
                    <Route path="/hotspots" element={<HotspotsPage />} />
                    <Route path="/survey" element={<SurveyPage />} />
                  </Route>

                  {/* Catch-all redirect to Home */}
                  <Route path="*" element={<Navigate to="/" replace />} />
                </Routes>
              </BrowserRouter>
            </FlagSyncProvider>
          </GrievanceProvider>
        </WalletProvider>
      </UserProfileProvider>
    </LanguageProvider>
  );
}

export default App;
