import React, { useEffect, useState } from 'react';
import AssociateForm from '../components/associate/AssociateForm';
import associateService from '../services/associateService';
import '../styles/associate.css';

/**
 * Page for registering a new associate profile (personal, professional,
 * and optional target client account selection).
 */
export default function AssociateRegistration({
    defaultUserId = '',
    lockUserId = false,
    availableAccounts: providedAccounts,
    onFetchAccounts,
    onRegistered,
}) {
    const [accounts, setAccounts] = useState(providedAccounts || []);
    const [accountsMessage, setAccountsMessage] = useState('');
    const [submitting, setSubmitting] = useState(false);
    const [serverError, setServerError] = useState('');
    const [serverFieldErrors, setServerFieldErrors] = useState(null);
    const [createdProfile, setCreatedProfile] = useState(null);

    useEffect(() => {
        if (Array.isArray(providedAccounts)) {
            setAccounts(providedAccounts);
            return undefined;
        }

        let cancelled = false;
        const loadAccounts = async () => {
            try {
                const fetcher = onFetchAccounts || associateService.getAvailableAccounts;
                const result = await fetcher();
                if (!cancelled) {
                    setAccounts(Array.isArray(result) ? result : []);
                    setAccountsMessage('');
                }
            } catch (error) {
                if (!cancelled) {
                    setAccounts([]);
                    setAccountsMessage(
                        'Client account list unavailable until Account Configuration (/api/v1/accounts) is integrated. You can still register without selecting an account.'
                    );
                }
            }
        };

        loadAccounts();
        return () => {
            cancelled = true;
        };
    }, [providedAccounts, onFetchAccounts]);

    const handleRegister = async (payload) => {
        setSubmitting(true);
        setServerError('');
        setServerFieldErrors(null);

        try {
            const created = await associateService.createProfile(payload);
            setCreatedProfile(created);
            if (onRegistered) {
                onRegistered(created);
            }
        } catch (error) {
            setServerError(error.message || 'Failed to register associate profile.');
            setServerFieldErrors(error.fieldErrors || null);
        } finally {
            setSubmitting(false);
        }
    };

    return (
        <div className="pd-assoc-shell">
            <div className="pd-assoc-header">
                <div>
                    <h1 className="pd-assoc-title">Associate Registration</h1>
                    <p className="pd-assoc-subtitle">
                        Create your associate profile and optionally choose a target client account.
                    </p>
                </div>
            </div>

            {createdProfile && (
                <div className="pd-assoc-alert pd-assoc-alert-success" role="status">
                    Profile registered successfully for <strong>{createdProfile.fullName}</strong> (ID:{' '}
                    {createdProfile.id}). You can now add technical skills and run skill gap analysis.
                </div>
            )}

            <AssociateForm
                mode="create"
                defaultUserId={defaultUserId}
                lockUserId={lockUserId}
                availableAccounts={accounts}
                accountsUnavailableMessage={accountsMessage}
                submitting={submitting}
                serverError={serverError}
                serverFieldErrors={serverFieldErrors}
                onSubmit={handleRegister}
            />
        </div>
    );
}
