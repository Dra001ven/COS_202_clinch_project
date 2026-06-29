import { useState, useEffect, useMemo, useCallback } from "react";

const API = "http://127.0.0.1:8080/api";
const PAGE_SIZE = 30;

// COLOURS
const S = {
  bg:"#1C0808", surface:"#2D0A0A", surface2:"#3D1010",
  gold:"#F5A623", goldDim:"#C4851C",
  red:"#C0392B", redDim:"#922B21",
  white:"#F5EFE6", muted:"#A08070", border:"#5C2020",
  green:"#27AE60", greenBg:"#0D3320",
  co:"#9B59B6", coBg:"#1E0A2E", coBorder:"#5B2C6F",
  absentBg:"#3D0D0D", startedBg:"#2D2000", blue:"#3498DB",
};

// HELPERS
async function apiFetch(path, method = "GET", body = null) {
  const opts = { method, headers: { "Content-Type": "application/json" } };
  if (body) opts.body = JSON.stringify(body);
  const res = await fetch(API + path, opts);
  if (!res.ok) throw new Error(`HTTP ${res.status}`);
  return res.json();
}

// SUB-COMPONENTS
function StatCard({ label, value, color, sub }) {
  return (
    <div style={{background:S.surface,border:`1px solid ${S.border}`,borderRadius:12,padding:"14px 18px",position:"relative",overflow:"hidden",flex:1,minWidth:110}}>
      <div style={{position:"absolute",top:0,left:0,right:0,height:3,background:color}}/>
      <div style={{fontSize:10,color:S.muted,textTransform:"uppercase",letterSpacing:"0.07em",marginBottom:6}}>{label}</div>
      <div style={{fontSize:30,fontWeight:700,color,lineHeight:1}}>{value ?? "N/A"}</div>
      {sub && <div style={{fontSize:10,color:S.muted,marginTop:4}}>{sub}</div>}
    </div>
  );
}

function StatusPill({ status }) {
  const cfg = status === "Submitted"
    ? {bg:S.greenBg, color:S.green, border:"1px solid #1A5C35", label:"Submitted"}
    : status === "Started"
    ? {bg:S.startedBg, color:"#F39C12", border:"1px solid #7D5A00", label:"In Progress"}
    : {bg:S.absentBg, color:S.red, border:`1px solid ${S.redDim}`, label:"Absent"};
  return (
    <span style={{display:"inline-flex",alignItems:"center",gap:5,padding:"3px 9px",borderRadius:20,fontSize:10,fontWeight:700,textTransform:"uppercase",background:cfg.bg,color:cfg.color,border:cfg.border}}>
      <span style={{width:5,height:5,borderRadius:"50%",background:cfg.color,display:"inline-block"}}/>
      {cfg.label}
    </span>
  );
}

function CoTag({ coFrom }) {
  return (
    <span style={{display:"inline-flex",alignItems:"center",gap:3,background:S.coBg,border:`1px solid ${S.coBorder}`,color:S.co,borderRadius:4,padding:"2px 7px",fontSize:10,fontWeight:700}}>
      CO {coFrom && <span style={{fontWeight:400,opacity:0.8,fontSize:9}}>{coFrom}</span>}
    </span>
  );
}

function Toast({ msg, visible, error }) {
  return (
    <div style={{position:"fixed",bottom:24,right:24,background:error?S.absentBg:S.greenBg,border:`1px solid ${error?S.redDim:"#1A5C35"}`,color:error?S.red:S.green,padding:"13px 18px",borderRadius:10,fontSize:13,fontWeight:500,zIndex:300,transition:"all 0.3s ease",transform:visible?"translateY(0)":"translateY(80px)",opacity:visible?1:0,maxWidth:400}}>
      {msg}
    </div>
  );
}

// EMAIL MODAL
function EmailModal({ exam, summary, onClose, onSend }) {
  const [query, setQuery]       = useState("");
  const [lecturers, setLecturers] = useState([]);
  const [selected, setSelected] = useState(null);
  const [sending, setSending]   = useState(false);

  useEffect(() => {
    if (query.trim().length < 2) { setLecturers([]); return; }
    apiFetch(`/lecturers/search?q=${encodeURIComponent(query)}`)
      .then(setLecturers).catch(console.error);
  }, [query]);

  async function handleSend() {
    if (!selected) return;
    setSending(true);
    try {
      await onSend(selected);
    } finally {
      setSending(false);
    }
  }

  const inp = {width:"100%",background:S.surface2,border:`1px solid ${S.border}`,color:S.white,padding:"9px 13px",borderRadius:8,fontFamily:"inherit",fontSize:13,marginBottom:12,outline:"none",boxSizing:"border-box"};

  return (
    <div onClick={onClose} style={{position:"fixed",inset:0,background:"rgba(0,0,0,0.82)",zIndex:200,display:"flex",alignItems:"center",justifyContent:"center"}}>
      <div onClick={e=>e.stopPropagation()} style={{background:S.surface,border:`1px solid ${S.border}`,borderRadius:16,padding:30,width:"100%",maxWidth:460}}>
        <div style={{fontSize:20,fontWeight:700,color:S.gold,marginBottom:4}}>Send Attendance Report</div>
        <div style={{fontSize:12,color:S.muted,marginBottom:20}}>Search the lecturer, their @elizadeuniversity.edu.ng email auto-fills.</div>

        <div style={{fontSize:11,color:S.muted,marginBottom:5}}>Search Lecturer</div>
        <input style={inp} placeholder="e.g. Dr. Adeleke or Prof. Nwosu" value={query}
          onChange={e=>{setQuery(e.target.value);setSelected(null);}} autoFocus/>

        {lecturers.length > 0 && !selected && (
          <div style={{background:S.surface2,border:`1px solid ${S.border}`,borderRadius:8,marginTop:-8,marginBottom:12,overflow:"hidden",maxHeight:180,overflowY:"auto"}}>
            {lecturers.map(l=>(
              <div key={l.staffId} onClick={()=>{setSelected(l);setQuery(l.fullName);setLecturers([]);}}
                style={{padding:"9px 13px",cursor:"pointer",borderBottom:`1px solid ${S.border}`}}
                onMouseOver={e=>e.currentTarget.style.background=S.surface}
                onMouseOut={e=>e.currentTarget.style.background="transparent"}>
                <div style={{fontSize:13,fontWeight:500}}>{l.fullName} <span style={{color:S.muted,fontSize:10}}>({l.deptCode})</span></div>
                <div style={{fontSize:11,color:S.muted,marginTop:2}}>{l.email}</div>
              </div>
            ))}
          </div>
        )}

        {selected && (
          <div style={{background:S.greenBg,border:"1px solid #1A5C35",borderRadius:8,padding:"11px 13px",marginBottom:12}}>
            <div style={{fontWeight:600,color:S.green,fontSize:13}}>{selected.fullName}</div>
            <div style={{fontSize:11,color:S.muted,marginTop:2}}>{selected.email}</div>
          </div>
        )}

        <div style={{fontSize:11,color:S.muted,marginBottom:5}}>Exam</div>
        <input style={{...inp,opacity:.55,cursor:"not-allowed",marginBottom:14}} readOnly
          value={`${exam?.courseCode} ${exam?.courseTitle} | ${exam?.examDate}`}/>

        {/* Summary */}
        <div style={{background:S.surface2,border:`1px solid ${S.border}`,borderRadius:8,padding:"12px 14px",marginBottom:16}}>
          {[[`Total Registered`,summary?.total,S.gold],[`Regular`,summary?.regular,S.blue],[`Carryover (CO)`,summary?.coCount,S.co],[`Submitted`,summary?.submitted,S.green],[`Absent`,summary?.absent,S.red]].map(([lbl,val,col])=>(
            <div key={lbl} style={{display:"flex",justifyContent:"space-between",padding:"3px 0",borderBottom:`1px solid ${S.border}`,fontSize:12}}>
              <span style={{color:S.muted}}>{lbl}</span>
              <span style={{color:col,fontWeight:600}}>{val ?? "N/A"}</span>
            </div>
          ))}
        </div>

        <div style={{display:"flex",gap:10}}>
          <button onClick={onClose} style={{flex:1,background:"transparent",border:`1px solid ${S.border}`,color:S.muted,padding:10,borderRadius:8,fontSize:13,cursor:"pointer"}}>Cancel</button>
          <button onClick={handleSend} disabled={!selected||sending}
            style={{flex:2,background:selected&&!sending?S.gold:"#5a4010",color:"#1C0808",border:"none",padding:10,borderRadius:8,fontWeight:700,fontSize:13,cursor:selected&&!sending?"pointer":"not-allowed",opacity:selected&&!sending?1:0.5}}>
            {sending?"Sending…":"Send Report"}
          </button>
        </div>
      </div>
    </div>
  );
}

// MAIN APP
export default function App() {
  const [exams, setExams]           = useState([]);
  const [examId, setExamId]         = useState(null);
  const [attendance, setAttendance] = useState([]);
  const [summary, setSummary]       = useState(null);
  const [loading, setLoading]       = useState(false);
  const [filter, setFilter]         = useState("all");
  const [search, setSearch]         = useState("");
  const [page, setPage]             = useState(1);
  const [showModal, setShowModal]   = useState(false);
  const [toast, setToast]           = useState({msg:"",visible:false,error:false});
  const [simulating, setSimulating] = useState(false);
  const [resetting, setResetting]   = useState(false);

  // Load exams on mount
  useEffect(() => {
    apiFetch("/exams")
      .then(data => {
        setExams(data);
        if (data.length > 0) setExamId(data[0].examId);
      })
      .catch(() => showToast("Cannot connect to server. Is the Java backend running?", true));
  }, []);

  // Load attendance when exam changes
  useEffect(() => {
    if (!examId) return;
    setLoading(true);
    setFilter("all"); setSearch(""); setPage(1);
    Promise.all([
      apiFetch(`/attendance?examId=${encodeURIComponent(examId)}`),
      apiFetch(`/attendance/summary?examId=${encodeURIComponent(examId)}`)
    ])
    .then(([att, sum]) => { setAttendance(att); setSummary(sum); })
    .catch(e => showToast("Failed to load attendance: " + e.message, true))
    .finally(() => setLoading(false));
  }, [examId]);

  function showToast(msg, error = false) {
    setToast({msg, visible:true, error});
    setTimeout(() => setToast(t=>({...t, visible:false})), 4500);
  }

  // Refresh attendance + summary from server
  async function refresh() {
    const [att, sum] = await Promise.all([
      apiFetch(`/attendance?examId=${encodeURIComponent(examId)}`),
      apiFetch(`/attendance/summary?examId=${encodeURIComponent(examId)}`)
    ]);
    setAttendance(att);
    setSummary(sum);
  }

  // Mark started
  const markStarted = useCallback(async (matNo) => {
    try {
      const res = await apiFetch(`/attendance/start`, "POST", { examId, matNo });
      if (res.success) {
        setAttendance(a => a.map(s => s.matNo === matNo ? {...s, status:"Started", startTime: new Date().toLocaleTimeString("en-GB")} : s));
        setSummary(s => s ? {...s, started:s.started+1, absent:s.absent-1} : s);
      } else {
        showToast(res.message || "Could not start exam for " + matNo, true);
      }
    } catch(e) { showToast("Error: " + e.message, true); }
  }, [examId]);

  // Mark submitted
  const markSubmitted = useCallback(async (matNo) => {
    try {
      const res = await apiFetch(`/attendance/submit`, "POST", { examId, matNo });
      if (res.success) {
        setAttendance(a => a.map(s => s.matNo === matNo
          ? {...s, status:"Submitted", submitTime: new Date().toLocaleTimeString("en-GB"),
             startTime: s.startTime || new Date().toLocaleTimeString("en-GB")}
          : s));
        setSummary(s => {
          if (!s) return s;
          const wasStarted = attendance.find(x=>x.matNo===matNo)?.status === "Started";
          return {...s, submitted:s.submitted+1, started:wasStarted?s.started-1:s.started, absent:wasStarted?s.absent:s.absent-1};
        });
        showToast("Attendance recorded for " + matNo);
      } else {
        showToast(res.message || "Could not record submission for " + matNo, true);
      }
    } catch(e) { showToast("Error: " + e.message, true); }
  }, [examId, attendance]);

  // Auto simulate 80%
  async function autoSimulate() {
    if (simulating) return;
    setSimulating(true);
    const pending = attendance.filter(s => s.status !== "Submitted");
    const count = Math.ceil(pending.length * 0.8);
    const shuffled = [...pending].sort(()=>Math.random()-.5).slice(0, count);
    showToast(`Simulating ${count} submissions…`);
    for (let i = 0; i < shuffled.length; i++) {
      await apiFetch(`/attendance/submit`, "POST", { examId, matNo: shuffled[i].matNo });
      if (i % 10 === 0) await refresh();
      await new Promise(r => setTimeout(r, 50));
    }
    await refresh();
    setSimulating(false);
    showToast(`Simulation complete, ${count} students submitted`);
  }

  // Reset all attendance (every exam) back to Absent
  async function resetAttendance() {
    if (resetting) return;
    setResetting(true);
    try {
      const res = await apiFetch("/attendance/reset", "POST", {});
      await refresh();
      showToast(res.message || "Attendance reset");
    } catch(e) {
      showToast("Error: " + e.message, true);
    } finally {
      setResetting(false);
    }
  }

  // Export and send
  async function handleSend(lecturer) {
    const exam = exams.find(e => e.examId === examId);
    try {
      const res = await apiFetch("/export-and-send", "POST", {
        examId,
        courseCode:  exam.courseCode,
        courseTitle: exam.courseTitle,
        examDate:    exam.examDate,
        lecturerEmail: lecturer.email,
        lecturerName:  lecturer.fullName,
      });
      setShowModal(false);
      if (res.success) showToast(`Report sent to ${lecturer.email}, ${res.submitted}/${res.total} submitted`);
      else showToast(res.message, true);
    } catch(e) { showToast(e.message, true); }
  }

  // Filtered & paginated list
  const filtered = useMemo(() => {
    const q = search.toLowerCase();
    return attendance.filter(s => {
      if (q && !s.fullName.toLowerCase().includes(q) && !s.matNo.toLowerCase().includes(q)) return false;
      if (filter === "CO")      return s.carryover;
      if (filter !== "all")     return s.status === filter;
      return true;
    });
  }, [attendance, filter, search]);

  const totalPages = Math.ceil(filtered.length / PAGE_SIZE);
  const pageItems  = filtered.slice((page-1)*PAGE_SIZE, page*PAGE_SIZE);
  const exam       = exams.find(e => e.examId === examId);
  const pct        = summary?.total ? Math.round((summary.submitted / summary.total) * 100) : 0;

  const btnStyle = (active, color=S.gold) => ({
    background:"transparent", border:`1px solid ${active?color:S.border}`,
    color:active?color:S.white, padding:"7px 13px", borderRadius:8,
    fontSize:12, cursor:"pointer", whiteSpace:"nowrap"
  });

  return (
    <div style={{background:S.bg,minHeight:"100vh",color:S.white,fontFamily:"Inter,system-ui,sans-serif",fontSize:14}}>

      {/* HEADER */}
      <div style={{background:S.surface,borderBottom:`1px solid ${S.border}`,padding:"0 28px",display:"flex",alignItems:"center",justifyContent:"space-between",height:62,position:"sticky",top:0,zIndex:100}}>
        <div style={{display:"flex",alignItems:"center",gap:12}}>
          <div style={{width:38,height:38,background:S.gold,borderRadius:8,display:"flex",alignItems:"center",justifyContent:"center",fontSize:16,fontWeight:700,color:"#1C0808"}}>EU</div>
          <div>
            <div style={{fontWeight:700,fontSize:15,color:S.gold}}>Elizade University</div>
            <div style={{fontSize:11,color:S.muted}}>CBT Attendance System, ICT Admin Portal</div>
          </div>
        </div>
        <div style={{display:"flex",gap:8}}>
          {[["Session","2025/2026"],["Semester","Second"],["Role","ICT Admin"]].map(([k,v])=>(
            <div key={k} style={{background:S.surface2,border:`1px solid ${S.border}`,borderRadius:20,padding:"4px 12px",fontSize:11,color:S.muted}}>
              {k}: <span style={{color:S.gold,fontWeight:600}}>{v}</span>
            </div>
          ))}
        </div>
      </div>

      <div style={{padding:"22px 28px",maxWidth:1400,margin:"0 auto"}}>

        {/* EXAM SELECTOR */}
        <div style={{background:S.surface,border:`1px solid ${S.border}`,borderRadius:12,padding:"16px 22px",marginBottom:18,display:"flex",alignItems:"center",gap:14,flexWrap:"wrap"}}>
          <div style={{fontSize:11,color:S.muted,textTransform:"uppercase",letterSpacing:"0.06em",whiteSpace:"nowrap"}}>Select Exam</div>
          <select value={examId||""} onChange={e=>setExamId(e.target.value)}
            style={{background:S.surface2,border:`1px solid ${S.border}`,color:S.white,padding:"8px 14px",borderRadius:8,fontFamily:"inherit",fontSize:13,cursor:"pointer",flex:1,minWidth:280,outline:"none"}}>
            {exams.map(e=>(
              <option key={e.examId} value={e.examId}>
                {e.courseCode} {e.courseTitle} ({e.totalRegistered} students)
              </option>
            ))}
          </select>
          {exam && (
            <div style={{display:"flex",gap:10,flexWrap:"wrap",marginLeft:"auto"}}>
              {[["Date",exam.examDate],["Time",exam.startTime],["Duration",exam.durationMin+" min"],["Venue",exam.venue]].map(([k,v])=>(
                <div key={k} style={{background:S.surface2,border:`1px solid ${S.border}`,borderRadius:6,padding:"5px 12px",fontSize:12}}>
                  <span style={{color:S.muted,marginRight:4}}>{k}</span><strong style={{color:S.gold}}>{v}</strong>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* STATS */}
        <div style={{display:"flex",gap:12,marginBottom:18,flexWrap:"wrap"}}>
          <StatCard label="Total Registered" value={summary?.total}     color={S.gold}   sub="On roster"/>
          <StatCard label="Regular"           value={summary?.regular}   color={S.blue}   sub="Standard students"/>
          <StatCard label="Carryover (CO)"    value={summary?.coCount}   color={S.co}     sub="Repeating course"/>
          <StatCard label="Submitted"         value={summary?.submitted} color={S.green}  sub="Paper submitted"/>
          <StatCard label="In Progress"       value={summary?.started}   color="#F39C12"  sub="Started, not done"/>
          <StatCard label="Absent"            value={summary?.absent}    color={S.red}    sub="Did not appear"/>
        </div>

        {/* PROGRESS */}
        <div style={{marginBottom:16}}>
          <div style={{display:"flex",justifyContent:"space-between",fontSize:12,color:S.muted,marginBottom:5}}>
            <span>Submission Progress</span><span>{pct}%</span>
          </div>
          <div style={{background:S.surface2,borderRadius:4,height:6,overflow:"hidden"}}>
            <div style={{height:"100%",background:`linear-gradient(90deg,${S.gold},${S.green})`,borderRadius:4,width:pct+"%",transition:"width 0.4s ease"}}/>
          </div>
        </div>

        {/* TOOLBAR */}
        <div style={{display:"flex",alignItems:"center",justifyContent:"space-between",marginBottom:12,gap:10,flexWrap:"wrap"}}>
          <div style={{display:"flex",gap:8,alignItems:"center",flexWrap:"wrap"}}>
            <div style={{fontWeight:700,fontSize:16,color:S.gold,whiteSpace:"nowrap"}}>{exam?.courseCode} {exam?.courseTitle}</div>
            <input placeholder="Name or mat no…" value={search} onChange={e=>{setSearch(e.target.value);setPage(1);}}
              style={{background:S.surface,border:`1px solid ${S.border}`,borderRadius:8,padding:"7px 13px",color:S.white,fontFamily:"inherit",fontSize:13,width:190,outline:"none"}}/>
            {[["all","All"],["Submitted","Submitted"],["Started","In Progress"],["Absent","Absent"],["CO","CO Only"]].map(([val,lbl])=>(
              <button key={val} style={btnStyle(filter===val, val==="CO"?S.co:S.gold)} onClick={()=>{setFilter(val);setPage(1);}}>{lbl}</button>
            ))}
          </div>
          <div style={{display:"flex",gap:8}}>
            <button onClick={resetAttendance} disabled={resetting}
              style={{background:"transparent",color:S.white,border:`1px solid ${S.border}`,padding:"8px 16px",borderRadius:8,fontWeight:600,fontSize:12,cursor:resetting?"not-allowed":"pointer"}}>
              {resetting?"Resetting…":"Reset to Absent"}
            </button>
            <button onClick={autoSimulate} disabled={simulating}
              style={{background:simulating?"#5a4010":S.gold,color:"#1C0808",border:"none",padding:"8px 16px",borderRadius:8,fontWeight:600,fontSize:12,cursor:simulating?"not-allowed":"pointer"}}>
              {simulating?"Simulating…":"Auto Simulate (80%)"}
            </button>
            <button onClick={()=>setShowModal(true)}
              style={{background:S.red,color:S.white,border:"none",padding:"8px 16px",borderRadius:8,fontWeight:600,fontSize:12,cursor:"pointer"}}>
              Export & Send
            </button>
          </div>
        </div>

        {/* TABLE */}
        <div style={{background:S.surface,border:`1px solid ${S.border}`,borderRadius:12,overflow:"hidden"}}>
          <div style={{padding:"9px 16px",background:S.surface2,borderBottom:`1px solid ${S.border}`,fontSize:12,color:S.muted,display:"flex",justifyContent:"space-between"}}>
            <span>{loading ? "Loading…" : `Showing ${Math.min((page-1)*PAGE_SIZE+1,filtered.length)} to ${Math.min(page*PAGE_SIZE,filtered.length)} of ${filtered.length} students`}</span>
            <span>{filtered.filter(s=>s.carryover).length} CO in view</span>
          </div>
          <div style={{overflowX:"auto",maxHeight:500,overflowY:"auto"}}>
            <table style={{width:"100%",borderCollapse:"collapse"}}>
              <thead>
                <tr style={{background:S.surface2}}>
                  {["#","Mat No","Full Name","Dept","Level","Type","Status","Start Time","Submit Time","Action"].map(h=>(
                    <th key={h} style={{padding:"10px 13px",textAlign:"left",fontSize:10,textTransform:"uppercase",letterSpacing:"0.07em",color:S.muted,borderBottom:`1px solid ${S.border}`,whiteSpace:"nowrap",position:"sticky",top:0,background:S.surface2,zIndex:5}}>{h}</th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {loading ? (
                  <tr><td colSpan={10} style={{padding:32,textAlign:"center",color:S.muted}}>Loading attendance data…</td></tr>
                ) : pageItems.map((s, i) => (
                  <tr key={s.matNo} style={{borderBottom:`1px solid ${S.border}`,background:s.carryover?"rgba(155,89,182,0.04)":"transparent"}}>
                    <td style={{padding:"9px 13px",color:S.muted,fontSize:11}}>{(page-1)*PAGE_SIZE+i+1}</td>
                    <td style={{padding:"9px 13px"}}><span style={{fontFamily:"monospace",fontSize:11,color:S.gold}}>{s.matNo}</span></td>
                    <td style={{padding:"9px 13px",fontSize:13}}>{s.fullName}</td>
                    <td style={{padding:"9px 13px"}}><span style={{background:S.surface2,border:`1px solid ${S.border}`,borderRadius:4,padding:"2px 7px",fontSize:10,fontWeight:600,color:S.muted}}>{s.deptCode}</span></td>
                    <td style={{padding:"9px 13px",fontSize:11,fontWeight:600}}>{s.level}</td>
                    <td style={{padding:"9px 13px"}}>{s.carryover ? <CoTag coFrom={s.coFrom}/> : <span style={{fontSize:10,color:S.muted}}>Regular</span>}</td>
                    <td style={{padding:"9px 13px"}}><StatusPill status={s.status}/></td>
                    <td style={{padding:"9px 13px",fontFamily:"monospace",fontSize:11,color:s.startTime?S.white:S.muted}}>{s.startTime||"N/A"}</td>
                    <td style={{padding:"9px 13px",fontFamily:"monospace",fontSize:11,color:s.submitTime?S.white:S.muted}}>{s.submitTime||"N/A"}</td>
                    <td style={{padding:"9px 13px"}}>
                      {s.status==="Absent"    && <button onClick={()=>markStarted(s.matNo)}  style={{background:"transparent",border:"1px solid #7D5A00",color:"#F39C12",padding:"4px 10px",borderRadius:6,fontSize:10,fontWeight:600,cursor:"pointer"}}>Start</button>}
                      {s.status==="Started"   && <button onClick={()=>markSubmitted(s.matNo)} style={{background:"transparent",border:"1px solid #1A5C35",color:S.green,padding:"4px 10px",borderRadius:6,fontSize:10,fontWeight:600,cursor:"pointer"}}>Submit</button>}
                      {s.status==="Submitted" && <span style={{fontSize:10,color:S.muted}}>Done</span>}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {/* PAGINATION */}
          {totalPages > 1 && (
            <div style={{display:"flex",alignItems:"center",justifyContent:"center",gap:6,padding:14,borderTop:`1px solid ${S.border}`,flexWrap:"wrap"}}>
              <button onClick={()=>setPage(p=>Math.max(1,p-1))} disabled={page===1}
                style={{background:S.surface2,border:`1px solid ${S.border}`,color:page===1?S.muted:S.white,padding:"5px 12px",borderRadius:6,fontSize:12,cursor:page===1?"not-allowed":"pointer",opacity:page===1?0.4:1}}>← Prev</button>
              {Array.from({length:totalPages},(_,i)=>i+1).filter(p=>p===1||p===totalPages||Math.abs(p-page)<=2).map((p,idx,arr)=>{
                const prev=arr[idx-1];
                return [
                  prev&&p-prev>1?<span key={"e"+p} style={{color:S.muted,padding:"0 4px"}}>…</span>:null,
                  <button key={p} onClick={()=>setPage(p)} style={{background:p===page?S.surface2:"transparent",border:`1px solid ${p===page?S.gold:S.border}`,color:p===page?S.gold:S.white,padding:"5px 11px",borderRadius:6,fontSize:12,cursor:"pointer",fontWeight:p===page?600:400}}>{p}</button>
                ];
              })}
              <button onClick={()=>setPage(p=>Math.min(totalPages,p+1))} disabled={page===totalPages}
                style={{background:S.surface2,border:`1px solid ${S.border}`,color:page===totalPages?S.muted:S.white,padding:"5px 12px",borderRadius:6,fontSize:12,cursor:page===totalPages?"not-allowed":"pointer",opacity:page===totalPages?0.4:1}}>Next →</button>
              <span style={{fontSize:12,color:S.muted,marginLeft:8}}>Page {page} of {totalPages}</span>
            </div>
          )}
        </div>
      </div>

      {showModal && <EmailModal exam={exam} summary={summary} onClose={()=>setShowModal(false)} onSend={handleSend}/>}
      <Toast msg={toast.msg} visible={toast.visible} error={toast.error}/>
    </div>
  );
}
