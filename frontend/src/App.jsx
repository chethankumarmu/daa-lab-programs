import React, { useState, useCallback, useRef, useEffect } from 'react';
import { MapContainer, TileLayer, Marker, Polyline, useMapEvents, Tooltip as LeafletTooltip, useMap } from 'react-leaflet';
import 'leaflet/dist/leaflet.css';
import axios from 'axios';
import L from 'leaflet';
import { Chart as ChartJS, CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend } from 'chart.js';
import { Bar } from 'react-chartjs-2';

ChartJS.register(CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend);

delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.7.1/images/marker-icon-2x.png',
  iconUrl:       'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.7.1/images/marker-icon.png',
  shadowUrl:     'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.7.1/images/marker-shadow.png',
});
const mkIcon = c => new L.Icon({
  iconUrl: `https://raw.githubusercontent.com/pointhi/leaflet-color-markers/master/img/marker-icon-2x-${c}.png`,
  shadowUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.7.1/images/marker-shadow.png',
  iconSize:[25,41], iconAnchor:[12,41], popupAnchor:[1,-34], shadowSize:[41,41],
});
const greenIcon = mkIcon('green');
const redIcon   = mkIcon('red');

const api = axios.create({ baseURL:'http://localhost:8080/api/route', timeout:20000 });

async function reverseGeocode(lat, lng) {
  try {
    const r = await fetch(`https://nominatim.openstreetmap.org/reverse?lat=${lat}&lon=${lng}&format=json&zoom=18`, { headers:{'Accept-Language':'en'} });
    const d = await r.json(); const a = d.address||{};
    const road = a.road||a.pedestrian||a.footway;
    const area = a.neighbourhood||a.suburb||a.town;
    const city = a.city||a.county||a.state;
    return (road&&area)?`${road}, ${area}`:(road&&city)?`${road}, ${city}`:road||area||city||`${lat.toFixed(4)},${lng.toFixed(4)}`;
  } catch { return `${lat.toFixed(4)},${lng.toFixed(4)}`; }
}

async function searchPlaces(q) {
  if (!q||q.length<2) return [];
  try {
    const r = await fetch(`https://nominatim.openstreetmap.org/search?q=${encodeURIComponent(q)}&format=json&limit=5`, { headers:{'Accept-Language':'en'} });
    return (await r.json()).map(x=>({ name:x.display_name.split(',').slice(0,3).join(',').trim(), lat:parseFloat(x.lat), lng:parseFloat(x.lon) }));
  } catch { return []; }
}

async function fetchRoadPath(slat,slng,elat,elng) {
  try {
    const r = await fetch(`https://router.project-osrm.org/route/v1/driving/${slng},${slat};${elng},${elat}?overview=full&geometries=geojson`);
    const d = await r.json();
    if (d.routes?.length) return d.routes[0].geometry.coordinates.map(([ln,la])=>[la,ln]);
  } catch {}
  return null;
}

function MapClicker({ fn }) { useMapEvents({ click(e){ fn(e.latlng); } }); return null; }

function MapFly({ to }) {
  const map = useMap();
  useEffect(() => { if(to) map.flyTo(to, 14, { duration:1.2 }); }, [to]);
  return null;
}

const ALGO = {
  DIJKSTRA:     { label:"DIJKSTRA'S",      color:'#facc15' }, // Cyber Yellow
  ASTAR:        { label:'A*_SEARCH',       color:'#38bdf8' }, // Neon Blue
  BIDIRECTIONAL:{ label:'BIDIRECTIONAL_A*', color:'#a78bfa' }, // Neon Purple
  CH:           { label:'CONTRACTION_H',   color:'#4ade80' }, // Neon Green
};

export default function App() {
  const [algo, setAlgo]         = useState('ASTAR');
  const [loading, setLoading]   = useState(false);
  const [result, setResult]     = useState(null);
  const [cmpData, setCmpData]   = useState(null);
  
  const [selMode, setSelMode]   = useState(null);
  const [geocoding, setGeo]     = useState(false);
  const [flyTo, setFlyTo]       = useState(null);
  const [view, setView]         = useState('route');
  const [error, setError]       = useState(null);

  const [startPt, setStartPt]     = useState(null);
  const [endPt,   setEndPt]       = useState(null);
  const [startName, setStartName] = useState('');
  const [endName,   setEndName]   = useState('');

  const [startQ, setStartQ] = useState(''); const [startSug, setStartSug] = useState([]);
  const [endQ,   setEndQ]   = useState(''); const [endSug,   setEndSug]   = useState([]);
  const stT = useRef(null); const enT = useRef(null);

  // Animation states
  const [playingAlgo, setPlayingAlgo] = useState(null);
  const [exploredAnim, setExploredAnim] = useState([]);
  const [routeAnim, setRouteAnim] = useState([]);

  const debounce = (q, setQ, setSug, timer) => {
    setQ(q); clearTimeout(timer.current);
    if (q.length<2){setSug([]);return;}
    timer.current = setTimeout(async()=>setSug(await searchPlaces(q)),400);
  };

  const pickSug = (s, setP, setN, setQ, setSug) => {
    setP({lat:s.lat,lng:s.lng}); setN(s.name.toUpperCase()); setQ(''); setSug([]);
    setFlyTo([s.lat,s.lng]);
  };

  const detectLoc = async (target) => {
    if(!navigator.geolocation) return;
    setGeo(true);
    navigator.geolocation.getCurrentPosition(async ({ coords:{latitude:lat,longitude:lng} }) => {
      const name = await reverseGeocode(lat,lng);
      setGeo(false);
      if(target==='START'){setStartPt({lat,lng});setStartName(name.toUpperCase());setFlyTo([lat,lng]);}
      else               {setEndPt({lat,lng});  setEndName(name.toUpperCase());  setFlyTo([lat,lng]);}
    }, ()=>setGeo(false));
  };

  const onMapClick = useCallback(async (latlng) => {
    const { lat, lng } = latlng;
    setGeo(true);
    const name = await reverseGeocode(lat,lng);
    setGeo(false);
    if(selMode==='START'){setStartPt({lat,lng});setStartName(name.toUpperCase());}
    else if(selMode==='END'){setEndPt({lat,lng});setEndName(name.toUpperCase());}
    setSelMode(null);
  }, [selMode]);

  const body = () => ({ startLat:startPt?.lat,startLng:startPt?.lng,endLat:endPt?.lat,endLng:endPt?.lng,algorithm:algo,graphId:1 });

  const findRoute = async () => {
    if (!startPt || !endPt) { setError('Please set both origin and destination points first.'); return; }
    setLoading(true); setError(null); setResult(null); setCmpData(null); setView('route');
    setPlayingAlgo(null); setExploredAnim([]); setRouteAnim([]);
    try {
      const [{ data }, rp] = await Promise.all([api.post('/find',body()), fetchRoadPath(startPt.lat,startPt.lng,endPt.lat,endPt.lng)]);
      const finalRoute = rp || (data.pathDetails||[]).map(n=>[n.lat,n.lng]);
      setResult({ ...data, finalRoute });
      playAnimation({ ...data, finalRoute }, ALGO[data.algorithm]?.label);
    } catch(e) { setError(e.message); }
    finally { setLoading(false); }
  };

  const compare = async () => {
    if (!startPt || !endPt) { setError('Please set both origin and destination points first.'); return; }
    setLoading(true); setError(null); setResult(null); setCmpData(null); setView('compare');
    setPlayingAlgo(null); setExploredAnim([]); setRouteAnim([]);
    try {
      const [{ data }, rp] = await Promise.all([api.post('/compare',body()), fetchRoadPath(startPt.lat,startPt.lng,endPt.lat,endPt.lng)]);
      const enhancedData = data.map(d => ({ ...d, finalRoute: rp || (d.pathDetails||[]).map(n=>[n.lat,n.lng]) }));
      setCmpData(enhancedData);
      playSequence(enhancedData);
    } catch(e) { setError(e.message); }
    finally { setLoading(false); }
  };

  const playSequence = async (dataList) => {
    for (const d of dataList) {
      if (d.visitedNodesDetails && d.visitedNodesDetails.length > 0) {
        await playAnimation(d, ALGO[d.algorithm]?.label);
        // Wait 1.5 seconds before next algo
        await new Promise(r => setTimeout(r, 1500));
      }
    }
  };

  const playAnimation = (data, algoLabel) => {
    return new Promise(resolve => {
      if (algoLabel) setPlayingAlgo(algoLabel);
      
      const visited = (data.visitedNodesDetails || []).map(n=>[n.lat,n.lng]);
      const path = data.finalRoute || [];
      
      setExploredAnim([]);
      setRouteAnim([]);
      
      let vIdx = 0;
      const vSteps = 30; // Animate traversal in 30 frames
      const vStepSize = Math.max(1, Math.floor(visited.length / vSteps));
      
      const vInt = setInterval(() => {
        vIdx += vStepSize;
        if (vIdx >= visited.length) {
          setExploredAnim(visited);
          clearInterval(vInt);
          
          // Now animate route
          let rIdx = 0;
          const rSteps = 20;
          const rStepSize = Math.max(1, Math.floor(path.length / rSteps));
          
          const rInt = setInterval(() => {
            rIdx += rStepSize;
            if (rIdx >= path.length) {
              setRouteAnim(path);
              clearInterval(rInt);
              resolve();
            } else {
              setRouteAnim(path.slice(0, rIdx));
            }
          }, 30);
          
        } else {
          setExploredAnim(visited.slice(0, vIdx));
        }
      }, 40);
    });
  };

  const maxN = Math.max(1,...(cmpData||[]).map(r=>r.nodesExplored));

  const barData = {
    labels: (cmpData||[]).map(r=>ALGO[r.algorithm]?.label||r.algorithm),
    datasets:[{
      label:'NODES_EXPLORED',
      data:(cmpData||[]).map(r=>r.nodesExplored),
      backgroundColor: (cmpData||[]).map(r=>ALGO[r.algorithm]?.color||'#d4d4d4'),
      borderRadius:2, borderSkipped:false,
    }],
  };
  const barOpts = { 
    responsive:true, maintainAspectRatio:false, 
    plugins:{ legend:{display:false} }, 
    scales:{ 
      y:{ticks:{color:'#8a8a8a', font:{family:"'JetBrains Mono', monospace"}}, grid:{color:'rgba(255,255,255,0.05)', borderDash:[4,4]}, border:{color:'transparent'}}, 
      x:{ticks:{color:'#8a8a8a', font:{family:"'JetBrains Mono', monospace"}}, grid:{display:false}} 
    } 
  };

  return (
    <div style={{ display:'flex', height:'100vh', width:'100vw' }}>
      
      {/* ── MAP AREA (Left) ── */}
      <div style={{ flex: 1, position: 'relative' }}>
        <MapContainer center={[20.5937, 78.9629]} zoom={5} zoomControl style={{ height:'100%',width:'100%' }}>
          <TileLayer url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png" maxZoom={19}/>
          <MapClicker fn={onMapClick}/>
          <MapFly to={flyTo}/>

          {startPt && (
            <Marker position={[startPt.lat,startPt.lng]} icon={greenIcon}>
              <LeafletTooltip permanent direction="top" offset={[0,-38]} className="mc-tooltip">
                {startName || 'ORIGIN'}
              </LeafletTooltip>
            </Marker>
          )}
          {endPt && (
            <Marker position={[endPt.lat,endPt.lng]} icon={redIcon}>
              <LeafletTooltip permanent direction="top" offset={[0,-38]} className="mc-tooltip">
                {endName || 'DESTINATION'}
              </LeafletTooltip>
            </Marker>
          )}

          {/* Solid line to represent original path visualization, if any */}
          {(!cmpData && !result) && routeAnim.length === 0 && (<>
            <Polyline positions={[]} color="#000000" weight={6} opacity={0.3}/>
          </>)}

          {/* Animated Final Route */}
          {routeAnim.length>1 && (
            <Polyline positions={routeAnim} color="#10b981" weight={6} opacity={0.9}/>
          )}
        </MapContainer>

        {playingAlgo && (
          <div className="map-toast" style={{ top: 60, color: '#38bdf8' }}>
            [ SYSTEM_TRAVERSAL_ACTIVE ] :: {playingAlgo}
          </div>
        )}

        {(selMode||geocoding||error) && (
          <div className="map-toast">
            {error ? `ERROR: ${error}` : geocoding ? 'RESOLVING_COORDINATE...' : `CLICK_MAP_TO_SET_${selMode}`}
          </div>
        )}
      </div>

      {/* ── RIGHT PANEL ── */}
      <div style={{ width: 400, background: 'var(--bg)', borderLeft: '1px solid var(--border)', display: 'flex', flexDirection: 'column', overflowY: 'auto' }}>
        
        {/* Header */}
        <div style={{ padding: '20px', borderBottom: '1px solid var(--border)' }}>
          <div style={{ fontSize: 16, fontWeight: 700, letterSpacing: '0.1em' }}>ROUTE_OPTIMIZER</div>
          <div style={{ fontSize: 9, color: 'var(--text-muted)', marginTop: 4, letterSpacing: '0.1em' }}>MISSION_CONTROL // GEO_ROUTING</div>
        </div>

        {/* Controls */}
        <div style={{ padding: '20px', borderBottom: '1px solid var(--border)' }}>
          
          {/* Algo */}
          <div className="mc-card">
            <div className="mc-card-title">ALGORITHM_SELECT</div>
            <select className="mc-input" value={algo} onChange={e=>setAlgo(e.target.value)}>
              <option value="ASTAR">A*_SEARCH</option>
              <option value="DIJKSTRA">DIJKSTRA'S</option>
              <option value="BIDIRECTIONAL">BIDIRECTIONAL_A*</option>
              <option value="CH">CONTRACTION_H</option>
            </select>
          </div>

          {/* Start */}
          <div className="mc-card">
            <div className="mc-card-title">ORIGIN_NODE</div>
            <div style={{ color: 'var(--text-muted)', marginBottom: 8 }}>{startName || '—'} {startPt && <span style={{ color: 'var(--text-dark)' }}>[{startPt.lat.toFixed(4)}, {startPt.lng.toFixed(4)}]</span>}</div>
            <div className="search-row" style={{ position: 'relative' }}>
              <input className="mc-input" placeholder="SEARCH_ORIGIN..." value={startQ} onChange={e=>debounce(e.target.value,setStartQ,setStartSug,stT)} />
              <button className={`mc-btn ${selMode==='START'?'active':''}`} onClick={()=>setSelMode(selMode==='START'?null:'START')} title="Map Pick">◎</button>
              <button className="mc-btn" onClick={()=>detectLoc('START')} title="GPS">⊕</button>
              {startSug.length>0 && (
                <div className="suggestions">
                  {startSug.map((s,i)=><div key={i} className="sug-item" onMouseDown={()=>pickSug(s,setStartPt,setStartName,setStartQ,setStartSug)}>{s.name}</div>)}
                </div>
              )}
            </div>
          </div>

          {/* End */}
          <div className="mc-card">
            <div className="mc-card-title">TARGET_NODE</div>
            <div style={{ color: 'var(--text-muted)', marginBottom: 8 }}>{endName || '—'} {endPt && <span style={{ color: 'var(--text-dark)' }}>[{endPt.lat.toFixed(4)}, {endPt.lng.toFixed(4)}]</span>}</div>
            <div className="search-row" style={{ position: 'relative' }}>
              <input className="mc-input" placeholder="SEARCH_TARGET..." value={endQ} onChange={e=>debounce(e.target.value,setEndQ,setEndSug,enT)} />
              <button className={`mc-btn ${selMode==='END'?'active':''}`} onClick={()=>setSelMode(selMode==='END'?null:'END')} title="Map Pick">◎</button>
              <button className="mc-btn" onClick={()=>detectLoc('END')} title="GPS">⊕</button>
              {endSug.length>0 && (
                <div className="suggestions">
                  {endSug.map((s,i)=><div key={i} className="sug-item" onMouseDown={()=>pickSug(s,setEndPt,setEndName,setEndQ,setEndSug)}>{s.name}</div>)}
                </div>
              )}
            </div>
          </div>

          {/* Action Buttons */}
          <div className="search-row" style={{ marginTop: 16 }}>
            <button className="mc-btn" style={{ flex: 1 }} onClick={findRoute} disabled={loading||!!selMode}>
              {loading&&view==='route' ? <><span className="spin"/> CALC...</> : 'EXECUTE'}
            </button>
            <button className="mc-btn" style={{ flex: 1 }} onClick={compare} disabled={loading||!!selMode}>
              {loading&&view==='compare' ? <><span className="spin"/> CALC...</> : 'COMPARE'}
            </button>
          </div>
        </div>

        {/* Results */}
        <div style={{ padding: '20px', flex: 1 }}>
          
          {view==='route' && result && (
            <div className="mc-card" style={{ position: 'relative', overflow: 'hidden' }}>
              <div style={{ position: 'absolute', top: 0, left: 0, width: 4, height: '100%', background: ALGO[result.algorithm]?.color||'#d4d4d4', boxShadow: `0 0 12px ${ALGO[result.algorithm]?.color||'#d4d4d4'}` }}/>
              <div className="mc-card-title" style={{ paddingLeft: 8 }}>GLOBAL_TELEMETRY</div>
              <div className="stat-row" style={{ paddingLeft: 8 }}>
                <span className="stat-label">ALGORITHM</span>
                <span className="stat-val" style={{ color: ALGO[result.algorithm]?.color||'#d4d4d4' }}>{ALGO[result.algorithm]?.label||result.algorithm}</span>
              </div>
              <div className="stat-row" style={{ paddingLeft: 8 }}>
                <span className="stat-label">LATENCY</span>
                <span className="stat-val">{result.executionTimeMs}<span className="stat-unit">MS</span></span>
              </div>
              <div className="stat-row" style={{ paddingLeft: 8 }}>
                <span className="stat-label">NODE_DENSITY</span>
                <span className="stat-val">{result.nodesExplored}<span className="stat-unit">N</span></span>
              </div>
              <div className="stat-row" style={{ paddingLeft: 8 }}>
                <span className="stat-label">DISTANCE</span>
                <span className="stat-val">{(result.totalDistance??0).toFixed(2)}<span className="stat-unit">KM</span></span>
              </div>
              <div className="stat-row" style={{ paddingLeft: 8 }}>
                <span className="stat-label">PATH_NODES</span>
                <span className="stat-val">{result.pathDetails?.length??0}<span className="stat-unit">N</span></span>
              </div>
            </div>
          )}

          {view==='compare' && cmpData && (
            <div className="mc-card">
              <div className="mc-card-title">TRAFFIC_DENSITY</div>
              {cmpData.map(r => {
                const meta = ALGO[r.algorithm] || { label: r.algorithm, color: '#d4d4d4' };
                return (
                  <div key={r.algorithm} style={{ marginBottom: 18 }}>
                    <div className="stat-row" style={{ marginBottom: 6 }}>
                      <span className="stat-label" style={{ color: meta.color, fontWeight: 700 }}>{meta.label}</span>
                      <span className="stat-val" style={{ fontSize: 10 }}>
                        <span style={{ color: 'var(--text)' }}>{r.executionTimeMs}</span><span className="stat-unit">MS</span>
                        <span style={{ color: 'var(--text-dark)', margin: '0 6px' }}>|</span>
                        <span style={{ color: 'var(--text)' }}>{r.nodesExplored}</span><span className="stat-unit">N</span>
                      </span>
                    </div>
                    <div className="mc-progress-bg" style={{ background: 'rgba(255,255,255,0.05)', overflow: 'visible' }}>
                      <div className="mc-progress-fill" style={{ width: `${(r.nodesExplored/maxN)*100}%`, background: meta.color, boxShadow: `0 0 10px ${meta.color}` }} />
                    </div>
                  </div>
                );
              })}
              <div style={{ height: 160, marginTop: 24, padding: 8, background: 'rgba(0,0,0,0.2)', border: '1px solid rgba(255,255,255,0.05)', borderRadius: 4 }}>
                <Bar data={barData} options={barOpts} />
              </div>
            </div>
          )}

          {!result && !cmpData && (
            <div style={{ textAlign: 'center', marginTop: 40, color: 'var(--text-dark)' }}>
              <div style={{ fontSize: 24, marginBottom: 8, animation: 'pulse 2s infinite' }}>◎</div>
              <div style={{ fontSize: 10, letterSpacing: '0.1em' }}>AWAITING_MISSION_INPUT</div>
            </div>
          )}

        </div>

      </div>
    </div>
  );
}
