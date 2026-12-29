/**
 * ============================================================================
 * SIM-PKA & SPJ DESA DOLOKGEDE - BACKEND GOOGLE APPS SCRIPT (code.gs)
 * Pemerintah Kabupaten Bojonegoro, Kecamatan Tambakrejo, Desa Dolokgede
 * ============================================================================
 * Fitur:
 * 1. Auto-setup 10 sheet terformat rapi melalui fungsi setupDatabase()
 * 2. REST-like API via doGet(e) & doPost(e) dengan parameter action
 * 3. LockService untuk mencegah tabrakan nomor surat / transaksi pencairan
 * 4. CacheService untuk akselerasi pembacaan Master_RAB di Android
 * 5. Upload Foto Progres (Material, 0%, 50%, 100%) ke Google Drive
 *    Folder otomatis: SPJ_DESA_DOLOKGEDE/[Tahun]/[PKA]
 * 6. Aggregator RPD hirarkis per Bidang (5.1 - 5.5) sesuai format a2.pdf
 */

var DRIVE_ROOT_NAME = 'SPJ_DESA_DOLOKGEDE';
var CACHE_RAB_KEY = 'CACHE_MASTER_RAB_V1';
var CACHE_TTL_SEC = 300; // 5 menit

var SHEETS = {
  Config: ['Key', 'Value'],
  Users: ['ID', 'Username', 'PIN', 'Nama_Lengkap', 'Jabatan', 'Role', 'Status'],
  Master_RAB: [
    'ID_RAB', 'Tahun_Anggaran', 'PKA', 'Kode_Keg', 'Nama_Kegiatan',
    'Kode_Rek', 'Uraian_Item', 'Sumber_Dana', 'Vol', 'Satuan',
    'Harga_Satuan', 'Jumlah_Pagu', 'Jenis_Belanja'
  ],
  Sumber_Dana_Termin: [
    'ID_Termin', 'Tahun_Anggaran', 'Sumber_Dana', 'Nama_Termin',
    'Persentase', 'Pagu_Termin', 'Status', 'Tgl_Mulai', 'Tgl_Selesai'
  ],
  Pencairan_RPD: [
    'ID_Pencairan', 'No_RPD', 'Tanggal', 'ID_Termin', 'Sumber_Dana', 'PKA',
    'Kode_Keg', 'Nama_Kegiatan', 'Kode_Rek', 'Uraian', 'Metode_Cair',
    'Bank_Tujuan', 'No_Rek_Tujuan', 'Nama_Penerima', 'Pagu', 'Cair_Lalu',
    'Permintaan_Sekarang', 'Jumlah_SD_Saat_Ini', 'Sisa_Dana',
    'Status_Verifikasi', 'Catatan', 'Tahun_Anggaran'
  ],
  SPJ_Header: [
    'ID_SPJ', 'ID_Pencairan', 'PKA', 'Nama_Kegiatan', 'Lokasi', 'Kode_Rek',
    'Sumber_Dana', 'No_Surat_Dasar', 'Tgl_Surat', 'Nilai_HPS', 'Nilai_Negosiasi',
    'Penyedia_Terpilih', 'Waktu_Pelaksanaan_Hari', 'Tgl_Mulai', 'Tgl_Selesai', 'Status_SPJ'
  ],
  SPJ_Survei_Harga: [
    'ID_Survei', 'ID_SPJ', 'Nama_Toko', 'Alamat_Toko', 'Nama_Pemberi_Ref',
    'NPWP_Toko', 'No_Penawaran', 'Total_Harga', 'Peringkat',
    'Status_Admin', 'Status_Teknis', 'Status_Harga', 'Keterangan'
  ],
  SPJ_Evaluasi_TPK: [
    'ID_Eval', 'ID_SPJ', 'Nama_TPK', 'Jabatan_TPK',
    'Status_Admin', 'Status_Teknis', 'Status_Harga', 'Keterangan'
  ],
  SPJ_Foto_Progres: [
    'ID_Foto', 'ID_SPJ', 'Kategori', 'Keterangan', 'Drive_File_URL', 'Timestamp'
  ],
  Log_Aktivitas: ['Timestamp', 'User', 'Aksi', 'Detail']
};

/**
 * Jalankan fungsi ini PERTAMA KALI dari Editor Apps Script
 * untuk membuat dan memformat seluruh 10 sheet database otomatis.
 */
function setupDatabase() {
  var ss = SpreadsheetApp.getActiveSpreadsheet();
  Object.keys(SHEETS).forEach(function(sheetName) {
    var headers = SHEETS[sheetName];
    var sh = ss.getSheetByName(sheetName);
    if (!sh) {
      sh = ss.insertSheet(sheetName);
    }
    if (sh.getLastRow() === 0) {
      sh.appendRow(headers);
      var hdrRange = sh.getRange(1, 1, 1, headers.length);
      hdrRange
        .setBackground('#0F5A43')
        .setFontColor('#FFFFFF')
        .setFontWeight('bold')
        .setVerticalAlignment('middle');
      sh.setFrozenRows(1);
      sh.setRowHeight(1, 30);
    }
  });

  // Seed default Config jika masih kosong
  var cfgSheet = ss.getSheetByName('Config');
  if (cfgSheet.getLastRow() <= 1) {
    var defaults = [
      ['pemkab', 'PEMERINTAH KABUPATEN BOJONEGORO'],
      ['kecamatan', 'KECAMATAN TAMBAKREJO'],
      ['desa', 'DESA DOLOKGEDE'],
      ['tahun_anggaran', '2027'],
      ['kades_nama', 'Nunuk Sri Rahayu'],
      ['sekdes_nama', 'Rudik Krisdianto'],
      ['bendahara_nama', 'Sugiyanto'],
      ['camat_nama', 'Kasmari, S.STP'],
      ['camat_nip', '19781120 199912 1 001'],
      ['tempat_ttd', 'Penari'],
      ['prefix_nomor_surat', '020/'],
      ['ppn_persen', '11']
    ];
    cfgSheet.getRange(2, 1, defaults.length, 2).setValues(defaults);
  }

  // Seed default Users jika masih kosong
  var usrSheet = ss.getSheetByName('Users');
  if (usrSheet.getLastRow() <= 1) {
    var users = [
      ['USR-01', 'sekdes', '1234', 'Rudik Krisdianto', 'Sekretaris Desa (Verifikator)', 'Admin', 'Aktif'],
      ['USR-02', 'bendahara', '1234', 'Sugiyanto', 'Bendahara Desa', 'Bendahara', 'Aktif'],
      ['USR-03', 'kades', '1234', 'Nunuk Sri Rahayu', 'Kepala Desa (PKPKD)', 'Kades', 'Aktif'],
      ['USR-04', 'bambang', '1111', 'BAMBANG TRIONO', 'Kaur TU & Umum (PKA)', 'PKA', 'Aktif'],
      ['USR-05', 'efendik', '2222', 'NUR EFENDIK', 'Kasi Kesejahteraan (PKA)', 'PKA', 'Aktif'],
      ['USR-06', 'irna', '3333', 'IRNA AYU K', 'Kasi Pelayanan (PKA)', 'PKA', 'Aktif'],
      ['USR-07', 'ali', '4444', 'ALI ROHMAD', 'Kasi Pemerintahan (PKA)', 'PKA', 'Aktif'],
      ['USR-08', 'miftakul', '5555', 'MIFTAKUL HUDA', 'Kaur Perencanaan (PKA)', 'PKA', 'Aktif']
    ];
    usrSheet.getRange(2, 1, users.length, 7).setValues(users);
  }

  logActivity('SYSTEM', 'SETUP_DATABASE', 'Database 10 sheet Desa Dolokgede siap digunakan.');
  return { ok: true, message: 'Setup 10 sheet selesai!' };
}

function doGet(e) {
  var action = (e && e.parameter && e.parameter.action) ? String(e.parameter.action) : 'ping';
  try {
    switch (action) {
      case 'ping':
        return jsonResponse({ ok: true, app: 'SIM-PKA & SPJ Desa Dolokgede', serverTime: new Date().toISOString() });
      case 'getConfig':
        return jsonResponse({ ok: true, data: sheetToObjects('Config') });
      case 'getUsers':
        return jsonResponse({ ok: true, data: sheetToObjects('Users') });
      case 'getRAB':
        return jsonResponse({ ok: true, data: getCachedRAB() });
      case 'getTermin':
        return jsonResponse({ ok: true, data: sheetToObjects('Sumber_Dana_Termin') });
      case 'getPencairan':
        return jsonResponse({ ok: true, data: sheetToObjects('Pencairan_RPD') });
      case 'getSPJ':
        return jsonResponse({
          ok: true,
          headers: sheetToObjects('SPJ_Header'),
          survei: sheetToObjects('SPJ_Survei_Harga'),
          evaluasi: sheetToObjects('SPJ_Evaluasi_TPK'),
          foto: sheetToObjects('SPJ_Foto_Progres')
        });
      case 'getRPDReport':
        var sumber = (e.parameter.sumberDana || 'DDS').toUpperCase();
        var tahun = Number(e.parameter.tahun || 2027);
        return jsonResponse({ ok: true, data: buildRPDAggregate(sumber, tahun) });
      default:
        return jsonResponse({ ok: false, error: 'Action GET tidak dikenal: ' + action });
    }
  } catch (err) {
    return jsonResponse({ ok: false, error: String(err) });
  }
}

function doPost(e) {
  var lock = LockService.getScriptLock();
  lock.waitLock(15000);
  try {
    var payload = JSON.parse(e.postData.contents || '{}');
    var action = payload.action || (e.parameter && e.parameter.action) || '';
    var actor = payload.user || 'AndroidApp';

    switch (action) {
      case 'login':
        return handleLogin(payload.username, payload.pin);
      case 'importRABBatch':
        return importRABBatch(payload.items || [], payload.mode || 'append', Number(payload.tahun || 2027), actor);
      case 'saveTermin':
        upsertRows('Sumber_Dana_Termin', 'ID_Termin', [payload.data]);
        logActivity(actor, 'SAVE_TERMIN', payload.data.ID_Termin);
        return jsonResponse({ ok: true });
      case 'savePencairan':
        return handleSavePencairan(payload.data, actor);
      case 'updatePencairanStatus':
        return handleUpdateStatus(payload.idPencairan, payload.status, payload.catatan, actor);
      case 'saveSPJ':
        if (payload.header) upsertRows('SPJ_Header', 'ID_SPJ', [payload.header]);
        if (payload.survei) upsertRows('SPJ_Survei_Harga', 'ID_Survei', payload.survei);
        if (payload.evaluasi) upsertRows('SPJ_Evaluasi_TPK', 'ID_Eval', payload.evaluasi);
        logActivity(actor, 'SAVE_SPJ', payload.header ? payload.header.ID_SPJ : '');
        return jsonResponse({ ok: true });
      case 'uploadFoto':
        return handleUploadFoto(payload, actor);
      case 'saveConfig':
        upsertRows('Config', 'Key', payload.items || []);
        logActivity(actor, 'SAVE_CONFIG', 'Profil desa diperbarui');
        return jsonResponse({ ok: true });
      default:
        return jsonResponse({ ok: false, error: 'Action POST tidak dikenal: ' + action });
    }
  } catch (err) {
    return jsonResponse({ ok: false, error: String(err) });
  } finally {
    lock.releaseLock();
  }
}

function handleLogin(username, pin) {
  var users = sheetToObjects('Users');
  var u = users.find(function(row) {
    return String(row.Username).toLowerCase() === String(username || '').toLowerCase() &&
           String(row.PIN) === String(pin || '') &&
           String(row.Status) === 'Aktif';
  });
  if (!u) return jsonResponse({ ok: false, error: 'Username atau PIN tidak valid.' });
  return jsonResponse({ ok: true, user: u });
}

function importRABBatch(items, mode, tahun, actor) {
  var sh = SpreadsheetApp.getActiveSpreadsheet().getSheetByName('Master_RAB');
  if (!sh) throw new Error('Sheet Master_RAB belum dibuat. Jalankan setupDatabase()');
  if (mode === 'replace') {
    var existing = sheetToObjects('Master_RAB').filter(function(r) {
      return Number(r.Tahun_Anggaran) !== tahun;
    });
    sh.getRange(2, 1, Math.max(1, sh.getLastRow() - 1), SHEETS.Master_RAB.length).clearContent();
    if (existing.length > 0) writeObjects(sh, SHEETS.Master_RAB, existing);
  }
  upsertRows('Master_RAB', 'ID_RAB', items);
  CacheService.getScriptCache().remove(CACHE_RAB_KEY);
  logActivity(actor, 'IMPORT_RAB', mode + ' TA ' + tahun + ' (' + items.length + ' baris)');
  return jsonResponse({ ok: true, imported: items.length });
}

function handleSavePencairan(row, actor) {
  if (!row.No_RPD) {
    var count = Math.max(1, SpreadsheetApp.getActiveSpreadsheet().getSheetByName('Pencairan_RPD').getLastRow());
    var padded = ('000' + count).slice(-3);
    row.No_RPD = '020/' + padded + '/RPD-' + (row.Sumber_Dana || 'DDS') + '/' + (row.Tahun_Anggaran || 2027);
  }
  upsertRows('Pencairan_RPD', 'ID_Pencairan', [row]);
  logActivity(actor, 'SAVE_PENCAIRAN', row.No_RPD + ' - ' + row.Permintaan_Sekarang);
  return jsonResponse({ ok: true, noRpd: row.No_RPD });
}

function handleUpdateStatus(idPencairan, status, catatan, actor) {
  var sh = SpreadsheetApp.getActiveSpreadsheet().getSheetByName('Pencairan_RPD');
  var data = sh.getDataRange().getValues();
  var headers = data[0];
  var idCol = headers.indexOf('ID_Pencairan');
  var stCol = headers.indexOf('Status_Verifikasi');
  var ctCol = headers.indexOf('Catatan');
  for (var i = 1; i < data.length; i++) {
    if (String(data[i][idCol]) === String(idPencairan)) {
      sh.getRange(i + 1, stCol + 1).setValue(status);
      if (ctCol >= 0) sh.getRange(i + 1, ctCol + 1).setValue(catatan || '');
      logActivity(actor, 'STATUS_RPD', idPencairan + ' -> ' + status);
      return jsonResponse({ ok: true });
    }
  }
  return jsonResponse({ ok: false, error: 'Transaksi tidak ditemukan' });
}

function handleUploadFoto(payload, actor) {
  var tahun = String(payload.tahun || '2027');
  var pka = String(payload.pka || 'UMUM').replace(/[\\\/:*?"<>|]/g, '_');
  var folder = getOrCreateNestedFolder([DRIVE_ROOT_NAME, tahun, pka]);
  var bytes = Utilities.base64Decode(payload.base64Data || '');
  var blob = Utilities.newBlob(bytes, payload.mimeType || 'image/jpeg', payload.fileName || ('foto_' + Date.now() + '.jpg'));
  var file = folder.createFile(blob);
  file.setSharing(DriveApp.Access.ANYONE_WITH_LINK, DriveApp.Permission.VIEW);
  var url = file.getUrl();

  upsertRows('SPJ_Foto_Progres', 'ID_Foto', [{
    ID_Foto: payload.idFoto || ('FT-' + Date.now()),
    ID_SPJ: payload.idSpj,
    Kategori: payload.kategori,
    Keterangan: payload.keterangan || '',
    Drive_File_URL: url,
    Timestamp: new Date().toISOString()
  }]);
  logActivity(actor, 'UPLOAD_FOTO', payload.idSpj + ' [' + payload.kategori + ']');
  return jsonResponse({ ok: true, url: url });
}

function buildRPDAggregate(sumberDana, tahun) {
  var rab = getCachedRAB().filter(function(r) {
    return String(r.Sumber_Dana).toUpperCase() === sumberDana && Number(r.Tahun_Anggaran) === tahun;
  });
  var cair = sheetToObjects('Pencairan_RPD').filter(function(p) {
    return String(p.Sumber_Dana).toUpperCase() === sumberDana && Number(p.Tahun_Anggaran) === tahun;
  });
  var map = {};
  rab.forEach(function(r) {
    var key = r.Kode_Rek + '|' + r.Uraian_Item;
    if (!map[key]) {
      map[key] = {
        kodeKeg: r.Kode_Keg, kodeRek: r.Kode_Rek, uraian: r.Uraian_Item,
        pagu: 0, cairLalu: 0, permintaanSekarang: 0
      };
    }
    map[key].pagu += Number(r.Jumlah_Pagu || 0);
  });
  cair.forEach(function(p) {
    var key = p.Kode_Rek + '|' + p.Uraian;
    if (map[key]) {
      if (p.Status_Verifikasi === 'Cair') map[key].cairLalu += Number(p.Permintaan_Sekarang || 0);
      else if (p.Status_Verifikasi === 'Diajukan' || p.Status_Verifikasi === 'Disetujui') {
        map[key].permintaanSekarang += Number(p.Permintaan_Sekarang || 0);
      }
    }
  });
  return Object.keys(map).map(function(k) {
    var row = map[k];
    row.jumlahSdSaatIni = row.cairLalu + row.permintaanSekarang;
    row.sisaDana = row.pagu - row.jumlahSdSaatIni;
    return row;
  });
}

function getCachedRAB() {
  var cache = CacheService.getScriptCache();
  var cached = cache.get(CACHE_RAB_KEY);
  if (cached) {
    try { return JSON.parse(cached); } catch (e) {}
  }
  var data = sheetToObjects('Master_RAB');
  try {
    var json = JSON.stringify(data);
    if (json.length < 95000) cache.put(CACHE_RAB_KEY, json, CACHE_TTL_SEC);
  } catch (e) {}
  return data;
}

function sheetToObjects(sheetName) {
  var sh = SpreadsheetApp.getActiveSpreadsheet().getSheetByName(sheetName);
  if (!sh || sh.getLastRow() <= 1) return [];
  var values = sh.getDataRange().getValues();
  var headers = values[0];
  return values.slice(1).map(function(row) {
    var obj = {};
    headers.forEach(function(h, idx) { obj[h] = row[idx]; });
    return obj;
  });
}

function upsertRows(sheetName, keyField, rows) {
  var sh = SpreadsheetApp.getActiveSpreadsheet().getSheetByName(sheetName);
  var headers = SHEETS[sheetName];
  var data = sh.getDataRange().getValues();
  var keyIdx = headers.indexOf(keyField);
  var rowIndexMap = {};
  for (var i = 1; i < data.length; i++) {
    rowIndexMap[String(data[i][keyIdx])] = i + 1;
  }
  rows.forEach(function(obj) {
    if (!obj) return;
    var vals = headers.map(function(h) { return obj[h] !== undefined ? obj[h] : ''; });
    var k = String(obj[keyField] || '');
    if (k && rowIndexMap[k]) {
      sh.getRange(rowIndexMap[k], 1, 1, headers.length).setValues([vals]);
    } else {
      sh.appendRow(vals);
    }
  });
}

function writeObjects(sh, headers, objects) {
  var matrix = objects.map(function(obj) {
    return headers.map(function(h) { return obj[h] !== undefined ? obj[h] : ''; });
  });
  sh.getRange(2, 1, matrix.length, headers.length).setValues(matrix);
}

function getOrCreateNestedFolder(names) {
  var current = DriveApp.getRootFolder();
  names.forEach(function(name) {
    var it = current.getFoldersByName(name);
    current = it.hasNext() ? it.next() : current.createFolder(name);
  });
  return current;
}

function logActivity(user, aksi, detail) {
  try {
    var sh = SpreadsheetApp.getActiveSpreadsheet().getSheetByName('Log_Aktivitas');
    if (sh) sh.appendRow([new Date().toISOString(), user, aksi, detail]);
  } catch (e) {}
}

function jsonResponse(obj) {
  return ContentService
    .createTextOutput(JSON.stringify(obj))
    .setMimeType(ContentService.MimeType.JSON);
}
