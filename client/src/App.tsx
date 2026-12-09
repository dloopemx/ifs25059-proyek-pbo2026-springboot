import React, { useState } from 'react';
import { Navbar } from './components/Navbar';
import { Hero } from './components/Hero';
import { TracksGrid } from './components/TracksGrid';
import { AiMatcherSection } from './components/AiMatcherSection';
import { Footer } from './components/Footer';
import { FeatureBar } from './components/FeatureBar';
import { TeamFinderSection } from './components/TeamFinderSection';
import { AuthModal } from './components/AuthModal';
import { AiAssistantWidget } from './components/AiAssistantWidget';
import { AuthProvider } from './context/AuthContext';

export function App() {
  const [selectedTracks, setSelectedTracks] = useState<string[]>([
    'Software & AI Hackathons',
    'UI/UX & Product Design',
  ]);

  const handleToggleTrack = (track: string) => {
    setSelectedTracks((prev) =>
      prev.includes(track) ? prev.filter((t) => t !== track) : [...prev, track]
    );
  };

  const handleSelectTrack = (trackName: string) => {
    setSelectedTracks((prev) => (prev.includes(trackName) ? prev : [...prev, trackName]));
    document.getElementById('matcher')?.scrollIntoView({ behavior: 'smooth' });
  };

  const scrollToSection = (id: string) => {
    document.getElementById(id)?.scrollIntoView({ behavior: 'smooth' });
  };

  return (
    <AuthProvider>
      <div className="min-h-screen flex flex-col bg-[hsl(var(--surface-dark))] text-white">
        <Navbar
          onStartMatching={() => scrollToSection('matcher')}
          onExploreTracks={() => scrollToSection('tracks')}
        />
        <FeatureBar />
        <main className="flex-1">
          <Hero
            onStartMatching={() => scrollToSection('matcher')}
            onExploreTracks={() => scrollToSection('tracks')}
          />
          <TracksGrid onSelectTrack={handleSelectTrack} />
          <AiMatcherSection
            selectedTracks={selectedTracks}
            onToggleTrack={handleToggleTrack}
          />
          <TeamFinderSection />
        </main>
        <Footer />
        <AuthModal />
        <AiAssistantWidget />
      </div>
    </AuthProvider>
  );
}

export default App;
