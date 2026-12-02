// P05 / US-012 — Remote command workflow: allow tenant owners/admins to create
// command requests and advance their state (approval → queued). Reads stay
// tenant-scoped for every management role. Dispatch to a real device still
// requires the Android Enterprise provider integration (not configured).
migrate((app) => {
  const c = app.findCollectionByNameOrId('mdm_commands');
  const read = "@request.auth.id != '' && @request.auth.tenant != '' && tenant = @request.auth.tenant && (@request.auth.role = 'owner' || @request.auth.role = 'admin' || @request.auth.role = 'security' || @request.auth.role = 'helpdesk' || @request.auth.role = 'auditor')";
  const edit = "(@request.auth.role = 'owner' || @request.auth.role = 'admin')";
  c.createRule = "@request.auth.tenant != '' && @request.body.tenant = @request.auth.tenant && " + edit;
  c.updateRule = read + " && @request.body.tenant:changed = false && " + edit;
  app.save(c);
}, (app) => {
  const c = app.findCollectionByNameOrId('mdm_commands');
  c.createRule = null;
  c.updateRule = null;
  app.save(c);
});
