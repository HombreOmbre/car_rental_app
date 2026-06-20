export default function StepSummary({
                                        selectedCompany, selectedPickupBranch, selectedReturnBranch,
                                        dateFrom, dateTo, selectedCar,
                                        onBack, onFinalize
                                    }) {
    const days = dateFrom && dateTo
        ? Math.ceil((new Date(dateTo) - new Date(dateFrom)) / (1000 * 60 * 60 * 24))
        : 0;

    const totalPrice = days > 0 ? (selectedCar.price * days).toFixed(0) : '-';

    const formatDate = (d) => d.split('-').reverse().join('.');

    const branchLabel = (branch) =>
        `${selectedCompany.name}, ${branch.city}, ul. ${branch.street} ${branch.buildingNumber}`;

    const row = (label, value) => (
        <div style={{ marginBottom: 12 }}>
            <strong>{label}: </strong>{value}
        </div>
    );

    return (
        <div className='card'>
            <p style={{ fontWeight: 700, marginBottom: 20 }}>Podsumowanie:</p>

            {row('Miejsce odbioru', branchLabel(selectedPickupBranch))}
            {row('Miejsce zwrotu', branchLabel(selectedReturnBranch))}

            <div style={{ display: 'flex', gap: 32, marginBottom: 12 }}>
                <div><strong>Data wypożyczenia:</strong> {formatDate(dateFrom)}</div>
                <div><strong>Data zwrotu:</strong> {formatDate(dateTo)}</div>
            </div>

            {row('Długość trwania', `${days} dni`)}
            {row('Wypożyczone auto', `${selectedCar.brand} ${selectedCar.model}`)}
            {row('Kwota do zapłaty za najem', `${totalPrice} zł`)}

            <div className='nav-row'>
                <button className='btn-outline' onClick={onBack}>← Wróć</button>
                <button className='btn-primary' onClick={onFinalize}>Finalizuj →</button>
            </div>
        </div>
    );
}