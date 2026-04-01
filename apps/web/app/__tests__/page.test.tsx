import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';

import Home from '../page';

describe('Home', () => {
  it('타이틀이 렌더링된다', () => {
    render(<Home />);
    expect(screen.getByText('AI Craft Hub')).toBeInTheDocument();
  });
});
