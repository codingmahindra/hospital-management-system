package com.portfolio.hospital;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
@Controller
public class DashboardController {
    @GetMapping(value="/dashboard",produces="text/html;charset=UTF-8")
    @ResponseBody
    public String dashboard() {
        return """
<!DOCTYPE html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Hospital Appointment Dashboard</title><style>
*{box-sizing:border-box}body{margin:0;background:#f4f7f9;color:#183144;font:15px system-ui,sans-serif}header{background:#12354a;color:white;padding:25px 5%;display:flex;justify-content:space-between;align-items:center;gap:12px}h1{margin:0;font-size:24px}h2{font-size:19px}main{max-width:1100px;margin:auto;padding:24px}.panel,.metric{background:white;border:1px solid #d9e3e9;border-radius:12px;padding:20px;margin-bottom:18px}.row{display:flex;gap:12px;align-items:end;flex-wrap:wrap}label{display:grid;gap:5px;font-weight:600;flex:1;min-width:150px}input,select,button{font:inherit;padding:11px;border:1px solid #b6c9d4;border-radius:7px}button{background:#087f83;color:white;border:0;font-weight:650;cursor:pointer}button.secondary{background:#486471}.metrics{display:grid;grid-template-columns:repeat(3,1fr);gap:12px}.metric strong{font-size:32px;display:block;margin-top:6px;color:#087f83}.muted{color:#597280}.tablewrap{overflow:auto}table{border-collapse:collapse;width:100%;text-align:left}th,td{padding:12px;border-bottom:1px solid #e5edf2;white-space:nowrap}th{background:#edf3f6}#msg{min-height:26px;color:#8d3e27}small{font-size:13px}@media(max-width:600px){.metrics{grid-template-columns:1fr}header{align-items:start;flex-direction:column}}
</style></head><body><header><div><h1>Hospital Appointment Dashboard</h1><small>Local portfolio demo · fictional data only</small></div><button class="secondary" id="logout" hidden>Sign out</button></header><main>
<section class="panel" id="login"><h2>Sign in</h2><form id="loginForm" class="row"><label>Username<input id="user" autocomplete="username" value="reader" required></label><label>Password<input id="password" type="password" autocomplete="current-password" required></label><button>Sign in</button></form></section>
<div id="msg" role="status" aria-live="polite"></div><section id="content" hidden>
<section class="panel"><h2>Appointment schedule</h2><form id="filter" class="row"><label>Doctor code<input id="doctor" placeholder="All doctors"></label><label>Date<input id="date" type="date"></label><label>Timing<select id="timing"><option value="">All appointments</option><option value="upcoming">Upcoming</option><option value="past">Past</option></select></label><button>Apply filters</button></form></section>
<section class="metrics"><article class="metric">Total<strong id="total">—</strong></article><article class="metric">Upcoming<strong id="upcoming">—</strong></article><article class="metric">Past<strong id="past">—</strong></article></section>
<section class="panel"><h2>Appointments</h2><div class="tablewrap"><table><thead><tr><th>ID</th><th>Demo patient</th><th>Doctor</th><th>Slot</th><th>Timing</th></tr></thead><tbody id="rows"></tbody></table></div><p id="empty" class="muted" hidden>No matching appointments.</p></section><section class="panel"><h2>Bookings by doctor</h2><ul id="counts"></ul></section></section></main>
<script>
const byId=id=>document.getElementById(id); let token=null;
function message(s){byId('msg').textContent=s}
function signedOut(){token=null;byId('login').hidden=false;byId('content').hidden=true;byId('logout').hidden=true;byId('rows').replaceChildren();byId('counts').replaceChildren()}
async function load(){
 const q=new URLSearchParams();for(const [k,v] of [['providerCode',byId('doctor').value.trim()],['date',byId('date').value],['timing',byId('timing').value]])if(v)q.set(k,v);
 const response=await fetch('/api/appointments/reports?'+q.toString(),{headers:{Authorization:'Bearer '+token}});
 if(response.status===401){signedOut();throw Error('Session expired. Sign in again.')}
 if(!response.ok)throw Error('Unable to load schedule.');
 const data=await response.json();for(const k of ['total','upcoming','past'])byId(k).textContent=data[k];
 const rows=byId('rows');rows.replaceChildren();for(const item of data.appointments){const tr=document.createElement('tr');for(const v of [item.id,item.visitorCode,item.providerCode,item.slot,item.timing]){const td=document.createElement('td');td.textContent=v;tr.append(td)}rows.append(tr)}
 byId('empty').hidden=data.appointments.length!==0;const counts=byId('counts');counts.replaceChildren();for(const [key,n] of Object.entries(data.byDoctor)){const li=document.createElement('li');li.textContent=key+': '+n;counts.append(li)}
}
byId('loginForm').addEventListener('submit',async e=>{e.preventDefault();message('');const p=byId('password');try{const r=await fetch('/api/auth/token',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({username:byId('user').value,password:p.value})});if(!r.ok)throw Error('Sign-in unsuccessful. Check your local demo credentials.');token=(await r.json()).accessToken;byId('login').hidden=true;byId('content').hidden=false;byId('logout').hidden=false;await load()}catch(e){message(e.message)}finally{p.value=''}});
byId('filter').addEventListener('submit',e=>{e.preventDefault();message('');load().catch(e=>message(e.message))});
byId('logout').addEventListener('click',()=>{signedOut();message('Signed out.')});
</script></body></html>
""";
    }
}
