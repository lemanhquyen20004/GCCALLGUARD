const {JSDOM}=require('jsdom'),assert=require('node:assert');
let s={power:true,spam:true,failed:false,rules:[[],[],[]],reports:{'0900000000':'Đáng ngờ|1'},community:true,daily:true,ads:false,fraud:true,updated:0,status:'',log:[]},held=false
const w=new JSDOM(require('fs').readFileSync('assets/index.html','utf8'),{beforeParse(w){w.scrollTo=()=>{};w.Guard={active:()=>held,request:()=>held=true,state:()=>JSON.stringify(s),save:d=>{Object.assign(s,JSON.parse(d));return true},sync:()=>{},alerts:()=>true,check:()=> 'Cảnh báo · Trang Trắng · Đáng ngờ (1 nhận xét)'}},runScripts:'dangerously',url:'file:///android_asset/index.html'}).window
const $=s=>w.document.querySelector(s),click=s=>$(s).click(),check=(s,v)=>assert($(s).textContent.includes(v),$(s).textContent+' expected '+v)
check('header','GC CALLGUARD')
check('.poster','BẬT BẢO VỆ')
click('.cta');w.refresh();check('.poster','ĐANG BẢO VỆ')
function submit(n){$('#phone').value=n;click('form .wide')}
for(let i=0;i<3;i++){w.addRule(i);submit(i?'+84912345678':'02488');assert.equal(s.rules[i][0],i?'0912345678':'02488');w.refresh();click('.card .gear');click('.danger');assert.equal(s.rules[i].length,0)}
w.go(0);click('.product');check('.row','Chặn số rác');click('.row');assert.equal(s.spam,false)
w.settings();click('#sheet .row');assert.equal(s.power,false)
console.log('UI PASS')
w.hide();w.go(0);w.updated()
check('#communityStatus','1 số')
click('button.card')
check('#sheet','Đáng ngờ')
click('#sheet .row:nth-of-type(5)')
assert.equal(s.ads,true)
w.hide();w.matches('+84900000000');check('#found','Đáng ngờ');click('#found button.action');submit('0900000000');check('#result','Cho qua · Cảnh báo')
w.hide();w.community();click('#syncButton');s.reports={};w.updated();check('#sheet','0 SỐ')
console.log('Community UI passed')
