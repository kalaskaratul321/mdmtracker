// Writes an immutable audit event whenever a tenant owner/admin creates or
// updates a managed record (policy, tracker, command, device). The actor is
// the authenticated user; the target is the record's human label. Command state
// advances (e.g. approval) and device registration are recorded so the trail is
// auditable. mdm_audit itself has no create/update rule — only this hook writes it.
onRecordCreateRequest((e) => {
  const auth = e.requestInfo().auth;
  e.next();
  const record = e.record;
  const collection = record.collection().name.replace('mdm_', '');
  const audit = new Record($app.findCollectionByNameOrId('mdm_audit'));
  audit.set('tenant', record.getString('tenant'));
  audit.set('actor', auth ? auth.getString('email') : 'System');
  audit.set('action', collection === 'commands' ? 'Command requested' : 'Created ' + collection);
  const name = record.getString('name') || record.getString('key');
  const target = name || [record.getString('action'), record.getString('device_name')].filter(Boolean).join(' · ') || record.id;
  audit.set('target', target);
  audit.set('outcome', 'Success');
  audit.set('correlation', record.id);
  $app.save(audit);
}, 'mdm_policies', 'mdm_tracker', 'mdm_commands', 'mdm_devices');

onRecordUpdateRequest((e) => {
  if (e.record.collection().name === 'mdm_policies' && e.record.original().getString('status') === 'Published') {
    throw new BadRequestError('Published policies are immutable. Create a new version.');
  }
  const auth = e.requestInfo().auth;
  e.next();
  const record = e.record;
  const collection = record.collection().name.replace('mdm_', '');
  const audit = new Record($app.findCollectionByNameOrId('mdm_audit'));
  audit.set('tenant', record.getString('tenant'));
  audit.set('actor', auth ? auth.getString('email') : 'System');
  audit.set('action', collection === 'commands' ? 'Command updated' : 'Updated ' + collection);
  const name = record.getString('name') || record.getString('key');
  const target = name || [record.getString('action'), record.getString('device_name')].filter(Boolean).join(' · ') || record.id;
  audit.set('target', target);
  audit.set('outcome', 'Success');
  audit.set('correlation', record.id);
  $app.save(audit);
}, 'mdm_policies', 'mdm_tracker', 'mdm_commands', 'mdm_devices');
