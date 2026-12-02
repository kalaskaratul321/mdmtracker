export function exportCsv(filename:string, headers:string[], rows:unknown[][]) {
 const cell = (value:unknown) => {let text=String(value??''); if(/^[=+@-]/.test(text)) text="'"+text; return '"'+text.replaceAll('"','""')+'"';};
 const blob=new Blob(['\uFEFF'+[headers,...rows].map(row=>row.map(cell).join(',')).join('\r\n')],{type:'text/csv;charset=utf-8;'});
 const url=URL.createObjectURL(blob);const link=document.createElement('a');link.href=url;link.download=filename;link.click();URL.revokeObjectURL(url);
}
