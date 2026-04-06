import { render, screen } from '@testing-library/react';
import App from './App';

test('renders home hero', () => {
  render(<App />);
  const heading = screen.getByRole('heading', { name: /làm bài và theo dõi kỳ thi/i });
  expect(heading).toBeInTheDocument();
});
