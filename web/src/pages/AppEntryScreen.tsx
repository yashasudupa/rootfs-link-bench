import React, { useState } from 'react';
import { SplashPage } from './SplashPage';
import { LanguagePage } from './LanguagePage';
import { PortalSelectionPage, PortalRole } from './PortalSelectionPage';
import { HomePage } from './HomePage';

export type OnboardingStep = 'SPLASH' | 'LANGUAGE' | 'PORTAL_SELECT' | 'MAIN';

interface AppEntryScreenProps {
  onStepChange?: (step: OnboardingStep) => void;
}

export const AppEntryScreen: React.FC<AppEntryScreenProps> = ({ onStepChange }) => {
  const [currentStep, setCurrentStep] = useState<OnboardingStep>(() => {
    return localStorage.getItem('urbansetu_onboarded') === 'true' ? 'MAIN' : 'SPLASH';
  });
  const [isFading, setIsFading] = useState<boolean>(false);

  const transitionTo = (nextStep: OnboardingStep) => {
    if (nextStep === 'MAIN') {
      localStorage.setItem('urbansetu_onboarded', 'true');
    }
    setIsFading(true);
    setTimeout(() => {
      setCurrentStep(nextStep);
      if (onStepChange) onStepChange(nextStep);
      setIsFading(false);
    }, 250);
  };

  return (
    <div
      className={`w-full h-full relative transition-opacity duration-250 ease-in-out ${
        isFading ? 'opacity-0' : 'opacity-100'
      }`}
    >
      {currentStep === 'SPLASH' && (
        <SplashPage onFinish={() => transitionTo('LANGUAGE')} />
      )}
      {currentStep === 'LANGUAGE' && (
        <LanguagePage onContinue={() => transitionTo('PORTAL_SELECT')} />
      )}
      {currentStep === 'PORTAL_SELECT' && (
        <PortalSelectionPage
          onSelectRole={(_role: PortalRole) => {
            transitionTo('MAIN');
          }}
        />
      )}
      {currentStep === 'MAIN' && (
        <HomePage />
      )}
    </div>
  );
};

export default AppEntryScreen;

