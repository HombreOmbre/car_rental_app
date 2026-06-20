export default function HomeScreen({ client, onRentals, onReserve }) {
    const name = client ? `${client.firstName} ${client.lastName}` : '...';

    return (
        <div className='card' style={{ textAlign: 'center', padding: '48px 24px' }}>
            <h2 style={{ fontSize: '1.8rem', marginBottom: 12 }}>Witaj, {name}!</h2>
            <p style={{ color: '#666', marginBottom: 40 }}>Co chcesz zrobić?</p>
            <div style={{ display: 'flex', gap: 16, justifyContent: 'center' }}>
                <button
                    className='btn-outline'
                    onClick={onRentals}
                    style={{ padding: '14px 32px', fontSize: '1rem' }}
                >
                    Pokaż rezerwacje
                </button>
                <button
                    className='btn-primary'
                    onClick={onReserve}
                    style={{ padding: '14px 32px', fontSize: '1rem' }}
                >
                    Zarezerwuj auto
                </button>
            </div>
        </div>
    );
}
