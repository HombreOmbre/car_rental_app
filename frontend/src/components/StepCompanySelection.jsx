export default function StepCompanySelection(
    {
        companies,
        selectedCompany,
        setSelectedCompany,
        selectedPickupBranch,
        setSelectedPickupBranch,
        selectedReturnBranch,
        setSelectedReturnBranch,
        dateFrom,
        setDateFrom,
        dateTo,
        setDateTo,
        onBack,
        onNext
    }) {
    const branches = selectedCompany?.rentalBranches ?? [];
    const canProceed = selectedCompany && selectedPickupBranch && setSelectedReturnBranch && dateFrom && dateTo;

    const handleCompanySelect = (company) => {
        setSelectedCompany(company);
        setSelectedPickupBranch(null);
        setSelectedReturnBranch(null);
    }

    return (
        <div className='card'>
            <div style={{ display: 'flex', gap: 32 }}>

                <div style={{ flex: 1 }}>
                    <p style={{ marginBottom: 12, fontWeight: 500 }}>Wybierz firmę wypożyczalni:</p>
                    {companies.map(c => (
                        <div
                            key={c.id}
                            onClick={() => handleCompanySelect(c)}
                            style={{
                                display: 'flex', alignItems: 'center', gap: 12,
                                padding: '12px 16px', marginBottom: 10, borderRadius: 8,
                                border: `2px solid ${selectedCompany?.id === c.id ? '#4CAF50' : '#ddd'}`,
                                background: selectedCompany?.id === c.id ? '#f1f8f1' : 'white',
                                cursor: 'pointer'
                            }}
                        >
                            <div style={{
                                width: 20, height: 20, borderRadius: '50%', flexShrink: 0,
                                border: `2px solid ${selectedCompany?.id === c.id ? '#4CAF50' : '#aaa'}`,
                                background: selectedCompany?.id === c.id ? '#4CAF50' : 'white',
                            }} />
                            <div>
                                <div style={{ fontWeight: 600 }}>{c.name}</div>
                                <div style={{ fontSize: '0.8rem', color: '#666' }}>
                                    {c.rentalBranches.length} {c.rentalBranches.length === 1 ? 'Oddział' : 'Oddziały'}
                                </div>
                            </div>
                        </div>
                    ))}
                </div>

                <div style={{ flex: 1 }}>
                    <p style={{ marginBottom: 12, fontWeight: 500 }}>Oddział i daty wypożyczenia:</p>

                    <label style={{ display: 'block', marginBottom: 4, fontSize: '0.85rem' }}>Oddział odbioru:</label>
                    <select
                        value={selectedPickupBranch?.id ?? ''}
                        onChange={e => setSelectedPickupBranch(branches.find(b => b.id === +e.target.value) ?? null)}
                        disabled={!selectedCompany}
                        style={{ width: '100%', padding: '8px 10px', marginBottom: 16, borderRadius: 6, border: '2px solid #4CAF50' }}
                    >
                        <option value="">-- wybierz --</option>
                        {branches.map(b => (
                            <option key={b.id} value={b.id}>{b.city} – {!b.street.startsWith('ul') ? 'ul. ' : ""}{b.street} {b.buildingNumber}</option>
                        ))}
                    </select>

                    <label style={{ display: 'block', marginBottom: 4, fontSize: '0.85rem' }}>Oddział zwrotu:</label>
                    <select
                        value={selectedReturnBranch?.id ?? ''}
                        onChange={e => setSelectedReturnBranch(branches.find(b => b.id === +e.target.value) ?? null)}
                        disabled={!selectedCompany}
                        style={{ width: '100%', padding: '8px 10px', marginBottom: 16, borderRadius: 6, border: '2px solid #4CAF50' }}
                    >
                        <option value="">-- wybierz --</option>
                        {branches.map(b => (
                            <option key={b.id} value={b.id}>{b.city} – {!b.street.startsWith('ul') ? 'ul. ' : ""}{b.street} {b.buildingNumber}</option>
                        ))}
                    </select>

                    <div style={{ display: 'flex', gap: 16 }}>
                        <div style={{ flex: 1 }}>
                            <label style={{ display: 'block', marginBottom: 4, fontSize: '0.85rem' }}>Data odbioru:</label>
                            <input type='date' value={dateFrom}
                                   onChange={e => setDateFrom(e.target.value)}
                                   min={new Date().toISOString().split('T')[0]}
                                   style={{ width: '100%', padding: '8px 10px', borderRadius: 6, border: '2px solid #4CAF50' }}
                            />
                        </div>
                        <div style={{ flex: 1 }}>
                            <label style={{ display: 'block', marginBottom: 4, fontSize: '0.85rem' }}>Data zwrotu:</label>
                            <input type='date' value={dateTo}
                                   onChange={e => setDateTo(e.target.value)}
                                   min={dateFrom || new Date().toISOString().split('T')[0]}
                                   style={{ width: '100%', padding: '8px 10px', borderRadius: 6, border: '2px solid #4CAF50' }}
                            />
                        </div>
                    </div>
                </div>
            </div>

            <div className='nav-row'>
                <button className='btn-outline' onClick={onBack}>← Wróć</button>
                <button className='btn-primary' onClick={onNext} disabled={!canProceed}>
                    Szukaj dostępnych aut →
                </button>
            </div>
        </div>
    );
}