const statusLabel = {
    RESERVED:  { text: 'Zarezerwowana', color: '#1565C0', bg: '#E3F2FD' },
    ACTIVE:    { text: 'Aktywna',       color: '#2E7D32', bg: '#E8F5E9' },
    COMPLETED: { text: 'Zakończona',    color: '#555',    bg: '#f0f0f0' },
    CANCELLED: { text: 'Anulowana',     color: '#c62828', bg: '#FFEBEE' },
};

const formatDate = (d) => d.split('-').reverse().join('.');

export default function RentalsList({ rentals, onBack }) {
    return (
        <div className='card'>
            <p style={{ fontWeight: 700, fontSize: '1.1rem', marginBottom: 20 }}>Twoje rezerwacje:</p>

            {rentals.length === 0 && (
                <p style={{ color: '#888' }}>Brak rezerwacji.</p>
            )}

            {rentals.map(r => {
                const s = statusLabel[r.status] ?? { text: r.status, color: '#333', bg: '#eee' };
                return (
                    <div key={r.id} style={{
                        border: '1px solid #ddd', borderRadius: 8,
                        padding: '14px 16px', marginBottom: 12
                    }}>
                        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 8 }}>
                            <span style={{ fontWeight: 600, fontSize: '1.05rem' }}>
                                {r.car.brand} {r.car.model}
                            </span>
                            <span style={{
                                background: s.bg, color: s.color,
                                padding: '3px 10px', borderRadius: 12, fontSize: '0.8rem', fontWeight: 600
                            }}>{s.text}</span>
                        </div>
                        <div style={{ fontSize: '0.88rem', color: '#555', display: 'flex', gap: 24 }}>
                            <span>Od: {formatDate(r.dateFrom)}</span>
                            <span>Do: {formatDate(r.dateTo)}</span>
                            <span>Odbiór: {r.pickupBranch.city}</span>
                            <span>Zwrot: {r.returnBranch.city}</span>
                            <span style={{ marginLeft: 'auto', fontWeight: 600, color: '#333' }}>
                                {r.totalPrice} zł
                            </span>
                        </div>
                    </div>
                );
            })}

            <div style={{ marginTop: 20 }}>
                <button className='btn-outline' onClick={onBack}>← Wróć</button>
            </div>
        </div>
    );
}
