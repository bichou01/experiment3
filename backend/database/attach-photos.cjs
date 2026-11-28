// One-time existing demonstration data upgrade; preserves all non-image fields.
const fs=require('fs');
async function main(){
 const products=await (await fetch('http://localhost:8081/api/products')).json();
 const files={1:'headphones',2:'smart-watch',3:'office-chair',4:'backpack',5:'keyboard',6:'mouse'};
 for(const p of products){if(!files[p.id]||p.imageUrl?.startsWith('/uploads/'))continue;
 const form=new FormData();form.append('file',new Blob([fs.readFileSync('backend/uploads/'+files[p.id]+'.jpg')],{type:'image/jpeg'}),files[p.id]+'.jpg');
 const result=await fetch('http://localhost:8081/api/uploads',{method:'POST',body:form});if(!result.ok)throw Error(await result.text());
 const image=await result.json();const saved=await fetch('http://localhost:8081/api/products/'+p.id,{method:'PUT',headers:{'Content-Type':'application/json'},body:JSON.stringify({...p,...image})});if(!saved.ok)throw Error(await saved.text());console.log('Photograph attached:',p.name)
 }
}main().catch(e=>{console.error(e);process.exitCode=1});
