import React, { useEffect, useRef } from 'react';
import gsap from 'gsap';
import { ScrollTrigger } from 'gsap/ScrollTrigger';

gsap.registerPlugin(ScrollTrigger);

interface SplitTextHeadingProps {
  text: string;
  as?: 'h1' | 'h2' | 'h3' | 'p' | 'div';
  className?: string;
  highlightWords?: string[];
  highlightClassName?: string;
  delay?: number;
  stagger?: number;
  triggerOnLoad?: boolean;
}

export const SplitTextHeading: React.FC<SplitTextHeadingProps> = ({
  text,
  as: Tag = 'h2',
  className = '',
  highlightWords = [],
  highlightClassName = 'text-gradient-brand',
  delay = 0.05,
  stagger = 0.065,
  triggerOnLoad = false,
}) => {
  const containerRef = useRef<HTMLElement | null>(null);

  useEffect(() => {
    const el = containerRef.current;
    if (!el) return;

    const wordEls = el.querySelectorAll('.split-word-inner');
    if (wordEls.length === 0) return;

    const ctx = gsap.context(() => {
      if (triggerOnLoad) {
        gsap.fromTo(
          wordEls,
          { y: '115%', opacity: 0 },
          {
            y: '0%',
            opacity: 1,
            duration: 0.78,
            ease: 'power3.out',
            stagger,
            delay,
          }
        );
      } else {
        gsap.fromTo(
          wordEls,
          { y: '115%', opacity: 0 },
          {
            y: '0%',
            opacity: 1,
            duration: 0.75,
            ease: 'power3.out',
            stagger,
            scrollTrigger: {
              trigger: el,
              start: 'top 86%',
              once: true,
            },
          }
        );
      }
    }, el);

    return () => ctx.revert();
  }, [text, triggerOnLoad, stagger, delay]);

  const lines = text.split('\n');

  return (
    <Tag ref={containerRef as any} className={className}>
      {lines.map((line, lineIdx) => {
        const words = line.trim().split(/\s+/);
        return (
          <span key={lineIdx} className="block">
            {words.map((word, wordIdx) => {
              const cleanWord = word.replace(/[^a-zA-Z0-9-]/g, '');
              const isHighlighted = highlightWords.some(
                (hw) => hw.toLowerCase() === cleanWord.toLowerCase()
              );

              return (
                <span
                  key={`${lineIdx}-${wordIdx}`}
                  className="inline-block overflow-hidden align-bottom pb-1 mr-[0.26em] last:mr-0"
                >
                  <span
                    className={`split-word-inner inline-block will-change-transform ${
                      isHighlighted ? highlightClassName : ''
                    }`}
                  >
                    {word}
                  </span>
                </span>
              );
            })}
          </span>
        );
      })}
    </Tag>
  );
};
