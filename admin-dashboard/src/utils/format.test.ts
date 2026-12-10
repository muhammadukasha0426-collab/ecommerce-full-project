import { describe, expect, it } from 'vitest';
import { formatBytes, formatPKR } from './format';

describe('format utilities', () => {
  it('formats PKR currency', () => {
    expect(formatPKR(12500)).toContain('12,500');
  });

  it('formats file sizes', () => {
    expect(formatBytes(1024)).toBe('1.0 KB');
    expect(formatBytes(0)).toBe('0 B');
  });
});
