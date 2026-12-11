// @vitest-environment jsdom
import { describe, expect, it } from 'vitest';
import { render, screen } from '@testing-library/react';
import { Product3DViewer } from './Product3DViewer';

describe('Product3DViewer', () => {
  it('renders 2D fallback when glbUrl is missing', () => {
    render(
      <Product3DViewer
        glbUrl={null}
        productName="Zari Lawn"
        fallback2D={<div data-testid="fallback-2d">2D Gallery</div>}
      />,
    );
    expect(screen.getByTestId('fallback-2d')).toBeTruthy();
  });
});
