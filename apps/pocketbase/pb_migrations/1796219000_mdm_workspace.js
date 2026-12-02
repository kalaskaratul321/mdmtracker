migrate((app) => {
  const users = app.findCollectionByNameOrId('users');
  let tenants;
  try { tenants = app.findCollectionByNameOrId('mdm_tenants'); } catch (_) {
    tenants = new Collection({name:'mdm_tenants',type:'base',fields:[{name:'name',type:'text',required:true,max:160},{name:'region',type:'text',max:100},{name:'quota',type:'number',min:1},{name:'created',type:'autodate',onCreate:true},{name:'updated',type:'autodate',onCreate:true,onUpdate:true}]});
    app.save(tenants);
  }
  users.fields.add(new RelationField({name:'tenant',collectionId:tenants.id,maxSelect:1}));
  users.fields.add(new SelectField({name:'role',values:['owner','admin','security','helpdesk','auditor','employee'],maxSelect:1}));
  users.createRule = null;
  users.updateRule = "id = @request.auth.id && @request.body.role:changed = false && @request.body.tenant:changed = false";
  users.deleteRule = null;
  users.listRule = "id = @request.auth.id || (@request.auth.tenant != '' && tenant = @request.auth.tenant && (@request.auth.role = 'owner' || @request.auth.role = 'admin'))";
  users.viewRule = users.listRule;
  app.save(users);
  tenants.listRule = "@request.auth.tenant = id";
  tenants.viewRule = tenants.listRule;
  tenants.updateRule = "@request.auth.tenant = id && @request.auth.role = 'owner'";
  app.save(tenants);
  const read = "@request.auth.id != '' && @request.auth.tenant != '' && tenant = @request.auth.tenant && (@request.auth.role = 'owner' || @request.auth.role = 'admin' || @request.auth.role = 'security' || @request.auth.role = 'helpdesk' || @request.auth.role = 'auditor')";
  const edit = "(@request.auth.role = 'owner' || @request.auth.role = 'admin')";
  const make = (name, fields, editable) => {
    let c;
    try { c = app.findCollectionByNameOrId(name); } catch (_) {
      c = new Collection({name,type:'base',fields:[{name:'tenant',type:'relation',collectionId:tenants.id,maxSelect:1,required:true},...fields,{name:'created',type:'autodate',onCreate:true},{name:'updated',type:'autodate',onCreate:true,onUpdate:true}],listRule:read,viewRule:read,createRule:editable ? "@request.auth.tenant != '' && @request.body.tenant = @request.auth.tenant && " + edit : null,updateRule:editable ? read + " && @request.body.tenant:changed = false && " + edit : null,deleteRule:null});
      app.save(c);
    }
    return c;
  };
  make('mdm_devices',[{name:'name',type:'text',max:160},{name:'model',type:'text',max:160},{name:'platform',type:'text',max:30},{name:'os',type:'text',max:30},{name:'ownership',type:'text',max:40},{name:'assigned_user',type:'text',max:160},{name:'group_name',type:'text',max:100},{name:'status',type:'text',max:40},{name:'last_seen',type:'date'},{name:'policy_name',type:'text',max:160}],false);
  make('mdm_policies',[{name:'name',type:'text',required:true,max:160},{name:'description',type:'text',max:1500},{name:'platform',type:'select',values:['Android Enterprise'],maxSelect:1,required:true},{name:'ownership',type:'select',values:['Corporate','BYOD'],maxSelect:1,required:true},{name:'status',type:'select',values:['Draft','Published'],maxSelect:1,required:true},{name:'version',type:'number',min:1},{name:'min_os',type:'number',min:10,max:30},{name:'require_password',type:'bool'},{name:'disable_camera',type:'bool'}],true);
  make('mdm_tracker',[{name:'key',type:'text',required:true,max:60},{name:'status',type:'select',required:true,values:['Not started','In progress','Blocked','Done','Open','Resolved'],maxSelect:1}],true);
  make('mdm_audit',[{name:'actor',type:'text',max:200},{name:'action',type:'text',max:200},{name:'target',type:'text',max:200},{name:'outcome',type:'text',max:60},{name:'correlation',type:'text',max:100}],false);
  make('mdm_commands',[{name:'action',type:'text',max:100},{name:'device_name',type:'text',max:160},{name:'reason',type:'text',max:1500},{name:'state',type:'text',max:60}],false);
}, (app) => {
  for (const name of ['mdm_commands','mdm_audit','mdm_tracker','mdm_policies','mdm_devices']) { try { app.delete(app.findCollectionByNameOrId(name)); } catch (_) {} }
  const users = app.findCollectionByNameOrId('users');
  users.fields.removeByName('tenant'); users.fields.removeByName('role');
  users.listRule = 'id = @request.auth.id'; users.viewRule = users.listRule; users.updateRule = users.listRule; app.save(users);
  try { app.delete(app.findCollectionByNameOrId('mdm_tenants')); } catch (_) {}
});
