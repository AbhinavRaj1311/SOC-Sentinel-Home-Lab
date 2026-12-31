import React from 'react';
import { FileQuestion } from 'lucide-react';
import { Link } from 'react-router-dom';
import { EmptyState } from '../components/common/EmptyState';

export function NotFoundPage() {
  return (
    <div className="flex min-h-screen items-center justify-center bg-soc-bg p-6">
      <div className="w-full max-w-lg">
        <EmptyState
          icon={FileQuestion}
          title="Page Not Found (404)"
          description="The requested route does not exist in SOC Sentinel."
          action={
            <Link to="/" className="soc-btn-primary">
              Go to Dashboard
            </Link>
          }
        />
      </div>
    </div>
  );
}
