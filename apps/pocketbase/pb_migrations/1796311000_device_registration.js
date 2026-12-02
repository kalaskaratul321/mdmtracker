// US-007/US-008 — Device registry: allow tenant owners/admins to register a
// device record (pending provider sync) and update its metadata. Reads stay
// tenant-scoped for every management role. Real device sync, status and
// last-seen still come from the Android Enterprise provider integration.
migrate((app) => {
  const c = app.findCollectionByNameOrId('mdm_devices');
  const read = "@request.auth.id != '' && @request.auth.tenant != '' && tenant = @request.auth.tenant && (@request.auth.role = 'owner' || @request.auth.role = 'admin' || @request.auth.role = 'security' || @request.auth.role = 'helpdesk' || @request.auth.role = 'auditor')";
  const edit = "(@request.auth.role = 'owner' || @request.auth.role = 'admin')";
  c.createRule = "@request.auth.tenant != '' && @request.body.tenant = @request.auth.tenant && " + edit;
  c.updateRule = read + " && @request.body.tenant:changed = false && " + edit;
  app.save(c);
}, (app) => {
  const c = app.findCollectionByNameOrId('mdm_devices');
  c.createRule = null;
  c.updateRule = null;
  app.save(c);
});
