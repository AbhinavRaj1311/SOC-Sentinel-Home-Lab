import React from 'react';
import { ShieldOff } from 'lucide-react';
import { Link } from 'react-router-dom';
import { EmptyState } from '../components/common/EmptyState';

export function UnauthorizedPage() {
  return (
    <div className="mx-auto max-w-lg py-12">
      <EmptyState
        icon={ShieldOff}
        title="Access Denied (403)"
        description="Your current analyst role does not have permission to view this page. Backend APIs also enforce this restriction."
        action={
          <Link to="/" className="soc-btn-primary">
            Return to Dashboard
          </Link>
        }
      />
    </div>
  );
}
