import { useState, useEffect } from 'react';

const QUOTES = [
    {
        greek: "Πάντες ἄνθρωποι τοῦ εἰδέναι ὀρέγονται φύσει.",
        spanish: "Todos los hombres desean por naturaleza saber.",
        author: "Aristóteles",
        book: "Metafísica, Libro I",
        bg: "https://images.unsplash.com/photo-1507842217343-583bb7270b66?w=1600&q=80"
    },
    {
        greek: "Ἡ παίδευσις ἐστιν ἐν μὲν εὐτυχίᾳ κόσμος, ἐν δὲ ἀτυχίᾳ καταφυγή.",
        spanish: "La educación es adorno en la prosperidad y refugio en la adversidad.",
        author: "Aristóteles",
        book: "Diógenes Laercio, Vidas de los filósofos ilustres",
        bg: "https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=1600&q=80"
    },
    {
        greek: "Per aspera ad astra.",
        spanish: "A través del esfuerzo, hacia las estrellas.",
        author: "Séneca",
        book: "Hércules Furioso, v. 437",
        bg: "https://images.unsplash.com/photo-1532012197267-da84d127e765?w=1600&q=80"
    },
    {
        greek: "La raíz del estudio es amarga, pero sus frutos son dulces.",
        spanish: "La raíz del estudio es amarga, pero sus frutos son dulces.",
        author: "Catón el Viejo",
        book: "Dicta Catonis",
        bg: "https://images.unsplash.com/photo-1592280771190-3e2e4d571952?w=1600&q=80"
    },
    {
        greek: "Scientia potentia est.",
        spanish: "El conocimiento es poder.",
        author: "Francis Bacon",
        book: "Meditationes Sacrae, 1597",
        bg: "https://images.unsplash.com/photo-1555993539-1732b0258235?w=1600&q=80"
    }
];

export default function Landing({ onEnter }) {
    const [idx, setIdx] = useState(0);
    const [fade, setFade] = useState(true);

    useEffect(() => {
        const t = setInterval(() => {
            setFade(false);
            setTimeout(() => {
                setIdx(i => (i + 1) % QUOTES.length);
                setFade(true);
            }, 500);
        }, 6000);
        return () => clearInterval(t);
    }, []);

    const q = QUOTES[idx];

    return (
        <div style={{
            minHeight: '100vh', display: 'flex', flexDirection: 'column',
            background: '#0d2035', position: 'relative', overflow: 'hidden'
        }}>
            {/* Background image */}
            <div style={{
                position: 'absolute', inset: 0,
                backgroundImage: `url(${q.bg})`,
                backgroundSize: 'cover', backgroundPosition: 'center',
                transition: 'opacity 0.8s ease',
                opacity: fade ? 0.18 : 0,
            }} />

            {/* Gradient overlay */}
            <div style={{
                position: 'absolute', inset: 0,
                background: 'linear-gradient(135deg, rgba(13,32,53,0.97) 0%, rgba(26,58,92,0.90) 50%, rgba(44,111,173,0.80) 100%)'
            }} />

            {/* Decorative circles */}
            <div style={{
                position: 'absolute', top: '-80px', right: '-80px',
                width: '400px', height: '400px', borderRadius: '50%',
                background: 'radial-gradient(circle, rgba(107,174,214,0.12) 0%, transparent 70%)',
                pointerEvents: 'none'
            }} />
            <div style={{
                position: 'absolute', bottom: '-60px', left: '-60px',
                width: '300px', height: '300px', borderRadius: '50%',
                background: 'radial-gradient(circle, rgba(74,144,217,0.10) 0%, transparent 70%)',
                pointerEvents: 'none'
            }} />

            {/* Content */}
            <div style={{
                position: 'relative', zIndex: 1,
                display: 'flex', flexDirection: 'column',
                alignItems: 'center', justifyContent: 'center',
                minHeight: '100vh', padding: '48px 24px', textAlign: 'center'
            }}>
                {/* Header */}
                <div style={{ marginBottom: '60px' }}>
                    <div style={{
                        display: 'inline-flex', alignItems: 'center', gap: '10px',
                        background: 'rgba(74,144,217,0.12)',
                        border: '1px solid rgba(107,174,214,0.25)',
                        borderRadius: '40px', padding: '6px 18px', marginBottom: '24px'
                    }}>
            <span style={{ fontSize: '11px', letterSpacing: '2.5px', textTransform: 'uppercase', color: '#6baed6', fontFamily: 'Jost, sans-serif' }}>
              Sistema de Gestión Académica
            </span>
                    </div>

                    <h1 style={{
                        fontFamily: "'Cormorant Garamond', Georgia, serif",
                        fontSize: 'clamp(44px, 6vw, 72px)',
                        fontWeight: 300, color: '#e8f4fd',
                        letterSpacing: '2px', lineHeight: 1.1,
                        marginBottom: '12px'
                    }}>
                        Universidad
                    </h1>
                    <div style={{
                        width: '60px', height: '1px',
                        background: 'linear-gradient(90deg, transparent, #6baed6, transparent)',
                        margin: '0 auto 16px'
                    }} />
                    <p style={{
                        fontFamily: "'Jost', sans-serif",
                        fontSize: '14px', fontWeight: 300,
                        color: 'rgba(232,244,253,0.55)',
                        letterSpacing: '3px', textTransform: 'uppercase'
                    }}>
                        Gestión · Conocimiento · Excelencia
                    </p>
                </div>

                {/* Quote card */}
                <div style={{
                    maxWidth: '680px', width: '100%',
                    background: 'rgba(255,255,255,0.05)',
                    backdropFilter: 'blur(12px)',
                    border: '1px solid rgba(107,174,214,0.20)',
                    borderRadius: '20px', padding: '40px 48px',
                    transition: 'opacity 0.5s ease',
                    opacity: fade ? 1 : 0,
                    marginBottom: '48px',
                    boxShadow: '0 8px 40px rgba(13,32,53,0.40)'
                }}>
                    {/* Greek quote */}
                    <p style={{
                        fontFamily: "'Cormorant Garamond', Georgia, serif",
                        fontSize: 'clamp(20px, 3vw, 28px)',
                        fontStyle: 'italic',
                        fontWeight: 400,
                        color: '#b8dff3',
                        lineHeight: 1.6,
                        marginBottom: '20px',
                    }}>
                        "{q.greek}"
                    </p>

                    {/* Divider */}
                    <div style={{
                        width: '40px', height: '1px',
                        background: 'rgba(107,174,214,0.35)',
                        margin: '0 auto 20px'
                    }} />

                    {/* Spanish translation */}
                    <p style={{
                        fontFamily: "'Cormorant Garamond', Georgia, serif",
                        fontSize: 'clamp(16px, 2.5vw, 21px)',
                        fontWeight: 300,
                        color: 'rgba(232,244,253,0.85)',
                        lineHeight: 1.6,
                        marginBottom: '20px',
                        fontStyle: 'italic'
                    }}>
                        "{q.spanish}"
                    </p>

                    {/* Author & book */}
                    <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: '4px' }}>
            <span style={{
                fontFamily: "'Jost', sans-serif",
                fontSize: '13px', fontWeight: 600,
                color: '#6baed6', letterSpacing: '1px'
            }}>
              — {q.author}
            </span>
                        <span style={{
                            fontFamily: "'Jost', sans-serif",
                            fontSize: '11px', fontWeight: 300,
                            color: 'rgba(232,244,253,0.40)', letterSpacing: '0.5px',
                            fontStyle: 'italic'
                        }}>
              {q.book}
            </span>
                    </div>
                </div>

                {/* Dots indicator */}
                <div style={{ display: 'flex', gap: '8px', marginBottom: '48px' }}>
                    {QUOTES.map((_, i) => (
                        <button
                            key={i}
                            onClick={() => { setFade(false); setTimeout(() => { setIdx(i); setFade(true); }, 300); }}
                            style={{
                                width: i === idx ? '24px' : '8px', height: '8px',
                                borderRadius: '4px',
                                background: i === idx ? '#6baed6' : 'rgba(107,174,214,0.25)',
                                border: 'none', cursor: 'pointer',
                                transition: 'all 0.3s ease', padding: 0
                            }}
                        />
                    ))}
                </div>

                {/* Enter button */}
                <button
                    onClick={onEnter}
                    style={{
                        fontFamily: "'Jost', sans-serif",
                        fontSize: '13px', fontWeight: 500,
                        letterSpacing: '2px', textTransform: 'uppercase',
                        padding: '14px 40px',
                        background: 'linear-gradient(135deg, #2c6fad, #4a90d9)',
                        color: '#e8f4fd',
                        border: '1px solid rgba(107,174,214,0.40)',
                        borderRadius: '40px', cursor: 'pointer',
                        boxShadow: '0 4px 20px rgba(44,111,173,0.40)',
                        transition: 'all 0.20s ease'
                    }}
                    onMouseEnter={e => { e.target.style.transform = 'translateY(-2px)'; e.target.style.boxShadow = '0 8px 28px rgba(44,111,173,0.55)'; }}
                    onMouseLeave={e => { e.target.style.transform = 'translateY(0)'; e.target.style.boxShadow = '0 4px 20px rgba(44,111,173,0.40)'; }}
                >
                    Ingresar al Sistema
                </button>
            </div>
        </div>
    );
}