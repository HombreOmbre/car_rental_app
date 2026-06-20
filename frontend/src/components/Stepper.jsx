export default function Stepper({currentStep}) {
    const steps = ['Wybór firmy', 'Dostępne auta', 'Finalizacja'];

    return (
        <div className='stepper'>
            {steps.map((label, i) => {
                const n = i + 1;
                return (
                    <div key={n} style={{display:'flex', alignItems: 'flex-start'}}>
                        <div className='step-item'>
                            <div className={`step-circle ${currentStep >= n ? 'active' : ""}`}>{n}</div>
                            <span className='step-label'>{label}</span>
                        </div>
                        {i < steps.length - 1 && <div className='step-line' />}
                    </div>
                );
            })}
        </div>
    );
}