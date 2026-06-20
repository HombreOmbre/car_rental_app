export default function StepCarSelection({
    cars,
    selectedCar,
    setSelectedCar,
    dateFrom,
    dateTo,
    onBack,
    onNext
}) {
    const days = dateFrom && dateTo ?
        Math.ceil((new Date(dateTo) - new Date(dateFrom)) / (1000 * 60 * 60 * 24)) :
        0;

    const fuelLabel = (car) => car.electric ? 'Elektryczny' : 'Spalinowy';
    const gearboxLabel = (car) => car.gearbox === 'AUTOMATIC' ? 'AUTOMAT' : 'MANUAL';
    const typeLabel = (car) => {
        switch (car.carType) {
            case 'SEDAN': return 'Sedan';
            case 'SUV': return 'Suv';
            case 'VAN': return 'Van';
            case 'COUPE': return 'Coupe';
            default: return car.carType;
        }
    };

    return (
        <div className='card'>
            <p style={{ marginBottom: 16, fontWeight: 500 }}>Dostępne auta:</p>

            {cars.length === 0 && (
                <p style={{ color: '#888' }}>Brak dostępnych aut w tym oddziale.</p>
            )}

            {cars.map(car => (
                <div
                    key={car.id}
                    style={{
                        border: `2px solid ${selectedCar?.id === car.id ? '#4CAF50' : '#ddd'}`,
                        borderRadius: 8, padding: '14px 16px', marginBottom: 12,
                        display: 'flex', alignItems: 'center', justifyContent: 'space-between'
                    }}
                >
                    <div>
                        <div style={{ fontWeight: 600, fontSize: '1.05rem', marginBottom: 8 }}>
                            {car.brand} {car.model}
                        </div>
                        <div style={{ display: 'flex', gap: 8 }}>
                            {[typeLabel(car), gearboxLabel(car), fuelLabel(car)].map(tag => (
                                <span key={tag} style={{
                                    border: '1px solid #ccc', borderRadius: 4,
                                    padding: '2px 8px', fontSize: '0.8rem'
                                }}>{tag}</span>
                            ))}
                        </div>
                    </div>

                    <div style={{ textAlign: 'right', display: 'flex', alignItems: 'center', gap: 16 }}>
                        <div>
                            <div style={{ fontWeight: 500 }}>{car.price} zł / dzień</div>
                            <div style={{ fontSize: '0.85rem', color: '#555' }}>
                                Łącznie: {days > 0 ? (car.price * days).toFixed(0) : '-'} zł
                            </div>
                        </div>
                        <button
                            className='btn-primary'
                            onClick={() => setSelectedCar(car)}
                            style={{ background: selectedCar?.id === car.id ? '#2E7D32' : '#388E3C', minWidth: 90 }}
                        >
                            {selectedCar?.id === car.id ? 'Wybrano' : 'Wybierz'}
                        </button>
                    </div>
                </div>
            ))}

            <div className='nav-row'>
                <button className='btn-outline' onClick={onBack}>← Wróć</button>
                <button className='btn-primary' onClick={onNext} disabled={!selectedCar}>
                    Dalej podsumowanie →
                </button>
            </div>
        </div>
    );
}