package com.futurafric.pointeuse.services.impl;

import com.futurafric.pointeuse.config.AuditConfig;
import com.futurafric.pointeuse.entity.*;
import com.futurafric.pointeuse.entity.enums.CommandStatus;
import com.futurafric.pointeuse.entity.enums.PunchStatus;
import com.futurafric.pointeuse.entity.enums.VerifyMode;
import com.futurafric.pointeuse.repositories.*;
import com.futurafric.pointeuse.services.AdmsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

@Slf4j
@Service
public class AdmsServiceImpl implements AdmsService {

    private static final DateTimeFormatter ZKTECO_DT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final DeviceRepository deviceRepository;
    private final EmployeRepository employeRepository;
    private final PunchRepository punchRepository;
    private final DeviceCommandRepository commandRepository;
    private final AdmsRawLogRepository rawLogRepository;
    private final Set<String> allowedSn;
    private final String defaultTimezone;

    public AdmsServiceImpl(
            DeviceRepository deviceRepository,
            EmployeRepository employeRepository,
            PunchRepository punchRepository,
            DeviceCommandRepository commandRepository,
            AdmsRawLogRepository rawLogRepository,
            @Value("${app.allowed-sn:}") String allowedSnConfig,
            @Value("${app.default-timezone:GMT}") String defaultTimezone) {
        this.deviceRepository = deviceRepository;
        this.employeRepository = employeRepository;
        this.punchRepository = punchRepository;
        this.commandRepository = commandRepository;
        this.rawLogRepository = rawLogRepository;
        this.allowedSn = allowedSnConfig == null || allowedSnConfig.isBlank()
                ? Set.of()
                : Set.of(allowedSnConfig.split("\\s*,\\s*"));
        this.defaultTimezone = defaultTimezone;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isDeviceAuthorized(String sn) {
        if (sn == null || sn.isBlank()) {
            return false;
        }
        if (!allowedSn.isEmpty() && !allowedSn.contains(sn)) {
            return false;
        }
        return deviceRepository.findBySerialNumber(sn)
                .map(DeviceEntity::getIsActive)
                .orElse(true);
    }

    @Override
    @Transactional
    public String handleHandshake(String sn, String clientIp, String pushVersion) {
        try {
            AuditConfig.setCurrentAuditor("DEVICE:" + sn);
            DeviceEntity device = getOrRegisterDevice(sn, clientIp, pushVersion);
            int tzHours = resolveZoneOffsetHours(device.getTimezoneId());
            log.info("ADMS handshake reçu : SN={}, IP={}, pushver={}, tz={}h", sn, clientIp, pushVersion, tzHours);

            return "GET OPTION FROM: " + sn + "\n"
                    + "Registry=yes\n"
                    + "RegistryCode=" + sn + "\n"
                    + "ServerVersion=3.1.2\n"
                    + "ServerName=ADMS\n"
                    + "PushProtVer=3.1.2\n"
                    + "ATTLOGStamp=" + safeStamp(device.getAttlogStamp()) + "\n"
                    + "OPERLOGStamp=" + safeStamp(device.getOperlogStamp()) + "\n"
                    + "ATTPHOTOStamp=" + safeStamp(device.getAttphotoStamp()) + "\n"
                    + "ErrorDelay=30\n"
                    + "Delay=10\n"
                    + "RequestDelay=2\n"
                    + "TransTimes=00:00;12:30;18:00\n"
                    + "TransInterval=1\n"
                    + "TransFlag=TransData AttLog\tOpLog\tAttPhoto\n"
                    + "TimeZone=" + tzHours + "\n"
                    + "Realtime=1\n"
                    + "Encrypt=None\n";
        } finally {
            AuditConfig.clearCurrentAuditor();
        }
    }

    @Override
    @Transactional
    public String handleRegistry(String sn, String clientIp, String body) {
        try {
            AuditConfig.setCurrentAuditor("DEVICE:" + sn);
            getOrRegisterDevice(sn, clientIp, null);
            log.info("ADMS registry reçu : SN={}, IP={}, body={}", sn, clientIp, body);
            return "RegistryCode=" + sn + "\n";
        } finally {
            AuditConfig.clearCurrentAuditor();
        }
    }

    @Override
    @Transactional
    public String handlePushInit(String sn, String clientIp) {
        try {
            AuditConfig.setCurrentAuditor("DEVICE:" + sn);
            DeviceEntity device = getOrRegisterDevice(sn, clientIp, null);
            String sessionId = UUID.randomUUID().toString().replace("-", "").toUpperCase(Locale.ROOT);
            int tzHours = resolveZoneOffsetHours(device.getTimezoneId());
            log.info("ADMS push init reçu : SN={}, IP={}, SessionID={}", sn, clientIp, sessionId);

            return "ServerVersion=3.1.2\n"
                    + "ServerName=ADMS\n"
                    + "PushVersion=3.1.2\n"
                    + "ErrorDelay=30\n"
                    + "RequestDelay=2\n"
                    + "TransTimes=00:00;12:30;18:00\n"
                    + "TransInterval=1\n"
                    + "TransTables=User Transaction\n"
                    + "TimeZone=" + tzHours + "\n"
                    + "Realtime=1\n"
                    + "SessionID=" + sessionId + "\n"
                    + "TimeoutSec=10\n";
        } finally {
            AuditConfig.clearCurrentAuditor();
        }
    }

    @Override
    @Transactional
    public int processData(String sn, String table, String stamp, String body, String clientIp) {
        try {
            AuditConfig.setCurrentAuditor("DEVICE:" + sn);
            DeviceEntity device = getOrRegisterDevice(sn, clientIp, null);
            String normalizedTable = table == null ? "" : table.trim().toUpperCase(Locale.ROOT);
            String safeBody = body == null ? "" : body;

            int lineCount = safeBody.isBlank() ? 0 : safeBody.split("\\R").length;
            AdmsRawLogEntity rawLog = new AdmsRawLogEntity();
            rawLog.setDeviceSn(sn);
            rawLog.setTableName(normalizedTable.isEmpty() ? "UNKNOWN" : normalizedTable);
            rawLog.setStamp(stamp);
            rawLog.setRowCount(lineCount);
            rawLog.setRawBody(safeBody);
            rawLogRepository.save(rawLog);

            int processed = 0;
            if ("ATTLOG".equals(normalizedTable)) {
                processed = processAttLog(device, safeBody);
                if (stamp != null && !stamp.isBlank()) {
                    device.setAttlogStamp(stamp.trim());
                }
            } else if ("RTLOG".equals(normalizedTable) || "TABLEDATA".equals(normalizedTable)) {
                log.info("ADMS {} payload SN={} : [{}]", normalizedTable, sn, safeBody);
                processed = processRtLog(device, safeBody);
            } else if ("OPERLOG".equals(normalizedTable)) {
                processed = processOperLog(safeBody);
                if (stamp != null && !stamp.isBlank()) {
                    device.setOperlogStamp(stamp.trim());
                }
            } else if ("ATTPHOTO".equals(normalizedTable) && stamp != null && !stamp.isBlank()) {
                device.setAttphotoStamp(stamp.trim());
            }

            deviceRepository.save(device);
            log.info("ADMS {} reçu de SN={} (IP={}) : {} ligne(s), {} traitée(s)",
                    normalizedTable, sn, clientIp, lineCount, processed);
            return processed;
        } finally {
            AuditConfig.clearCurrentAuditor();
        }
    }

    @Override
    @Transactional
    public String pollCommands(String sn, String clientIp) {
        if (sn == null || sn.isBlank()) {
            return "OK";
        }
        try {
            AuditConfig.setCurrentAuditor("DEVICE:" + sn);
            DeviceEntity device = getOrRegisterDevice(sn, clientIp, null);
            List<DeviceCommandEntity> pending = commandRepository
                    .findByDeviceIdAndStatusOrderByIdAsc(device.getId(), CommandStatus.PENDING);

            if (pending.isEmpty()) {
                return "OK";
            }

            Instant now = Instant.now();
            StringBuilder response = new StringBuilder();
            for (DeviceCommandEntity cmd : pending) {
                cmd.setStatus(CommandStatus.SENT);
                cmd.setSentAt(now);
                response.append("C:").append(cmd.getId()).append(":").append(cmd.getPayload()).append("\n");
            }
            commandRepository.saveAll(pending);
            log.info("ADMS {} commande(s) envoyée(s) à SN={}", pending.size(), sn);
            return response.toString();
        } finally {
            AuditConfig.clearCurrentAuditor();
        }
    }

    @Override
    @Transactional
    public String acknowledgeCommand(String sn, String body) {
        if (body == null || body.isBlank()) {
            return "OK";
        }
        try {
            AuditConfig.setCurrentAuditor("DEVICE:" + (sn == null ? "UNKNOWN" : sn));
            String[] lines = body.split("\\R");
            Instant now = Instant.now();
            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }
                Map<String, String> params = parseQueryLikeLine(line);
                String idStr = params.get("ID");
                if (idStr == null) {
                    continue;
                }
                try {
                    long cmdId = Long.parseLong(idStr);
                    int returnCode = parseIntSafe(params.get("Return"), -1);
                    commandRepository.findById(cmdId).ifPresent(cmd -> {
                        cmd.setReturnCode(returnCode);
                        cmd.setAckedAt(now);
                        cmd.setStatus(returnCode == 0 ? CommandStatus.ACK_OK : CommandStatus.ACK_ERROR);
                        commandRepository.save(cmd);
                        log.info("ADMS accusé commande SN={} : id={}, returnCode={}", sn, cmdId, returnCode);
                    });
                } catch (NumberFormatException ex) {
                    log.warn("ID de commande ADMS invalide reçu du terminal {}: {}", sn, idStr);
                }
            }
            return "OK";
        } finally {
            AuditConfig.clearCurrentAuditor();
        }
    }

    private int processAttLog(DeviceEntity device, String body) {
        if (body.isBlank()) {
            return 0;
        }
        ZoneId zoneId = resolveZoneId(device.getTimezoneId());
        int savedCount = 0;

        for (String line : body.split("\\R")) {
            if (line.isBlank()) {
                continue;
            }
            String[] cols = line.split("\t");
            if (cols.length < 2) {
                log.warn("Ligne ATTLOG ignorée (colonnes insuffisantes): {}", line);
                continue;
            }

            String pin = cols[0].trim();
            Instant punchedAt;
            try {
                LocalDateTime localDt = LocalDateTime.parse(cols[1].trim(), ZKTECO_DT_FORMAT);
                punchedAt = localDt.atZone(zoneId).toInstant();
            } catch (DateTimeParseException ex) {
                log.warn("Date ATTLOG invalide ignorée: {}", cols[1]);
                continue;
            }

            int rawStatus = cols.length > 2 ? parseIntSafe(cols[2].trim(), 0) : 0;
            int rawVerify = cols.length > 3 ? parseIntSafe(cols[3].trim(), 0) : 0;
            String workCode = cols.length > 4 ? cols[4].trim() : null;

            if (savePunchIfAbsent(device, pin, punchedAt, rawStatus, rawVerify, workCode, line)) {
                savedCount++;
            }
        }
        return savedCount;
    }

    private int processRtLog(DeviceEntity device, String body) {
        if (body.isBlank()) {
            return 0;
        }
        ZoneId zoneId = resolveZoneId(device.getTimezoneId());
        int savedCount = 0;

        for (String line : body.split("\\R")) {
            if (line.isBlank()) {
                continue;
            }
            Map<String, String> fields = parseTabKeyValue(line);
            String pin = fields.get("pin");
            String timeStr = fields.get("time");
            if (pin == null || pin.isBlank() || "0".equals(pin.trim()) || timeStr == null || timeStr.isBlank()) {
                continue;
            }
            Instant punchedAt;
            try {
                LocalDateTime localDt = LocalDateTime.parse(timeStr.trim(), ZKTECO_DT_FORMAT);
                punchedAt = localDt.atZone(zoneId).toInstant();
            } catch (DateTimeParseException ex) {
                log.warn("Date RTLOG invalide ignorée: {}", timeStr);
                continue;
            }
            int rawStatus = parseIntSafe(fields.get("inoutstatus"), 0);
            int rawVerify = parseIntSafe(fields.get("verifytype"), 0);

            if (savePunchIfAbsent(device, pin.trim(), punchedAt, rawStatus, rawVerify, null, line)) {
                savedCount++;
            }
        }
        return savedCount;
    }

    private boolean savePunchIfAbsent(
            DeviceEntity device,
            String pin,
            Instant punchedAt,
            int rawStatus,
            int rawVerify,
            String workCode,
            String rawLine) {
        boolean alreadyExists = punchRepository.existsByDeviceIdAndDevicePinAndPunchedAtAndRawStatusCode(
                device.getId(), pin, punchedAt, rawStatus);
        if (alreadyExists) {
            return false;
        }

        PunchEntity punch = new PunchEntity();
        punch.setDevice(device);
        punch.setDevicePin(pin);
        punch.setEmployee(employeRepository.findByDevicePin(pin).orElse(null));
        punch.setPunchedAt(punchedAt);
        punch.setRawStatusCode(rawStatus);
        punch.setPunchStatus(PunchStatus.fromZktecoCode(rawStatus));
        punch.setRawVerifyCode(rawVerify);
        punch.setVerifyMode(VerifyMode.fromZktecoCode(rawVerify));
        punch.setWorkCode(workCode);
        punch.setRawLine(rawLine);
        punch.setIsManualCorrection(false);

        punchRepository.save(punch);
        return true;
    }

    private int processOperLog(String body) {
        if (body.isBlank()) {
            return 0;
        }
        int processed = 0;
        for (String line : body.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (trimmed.startsWith("USER ")) {
                handleUserSyncLine(trimmed.substring(5));
                processed++;
            } else if (trimmed.startsWith("FP ")) {
                markBiometricFlag(trimmed.substring(3), false, true);
                processed++;
            } else if (trimmed.startsWith("FACE ") || trimmed.startsWith("BIOPHOTO ")) {
                String payload = trimmed.substring(trimmed.indexOf(' ') + 1);
                markBiometricFlag(payload, true, false);
                processed++;
            }
        }
        return processed;
    }

    private void handleUserSyncLine(String keyValueTabLine) {
        Map<String, String> fields = parseTabKeyValue(keyValueTabLine);
        String pin = fields.get("PIN");
        if (pin == null || pin.isBlank()) {
            return;
        }
        EmployeEntity employee = employeRepository.findByDevicePin(pin).orElseGet(() -> {
            EmployeEntity created = new EmployeEntity();
            created.setDevicePin(pin);
            created.setMatricule("PIN-" + pin);
            created.setFirstName("Agent");
            created.setLastName(pin);
            return created;
        });

        String name = fields.get("Name");
        if (name != null && !name.isBlank() && employee.getId() == null) {
            String[] parts = name.trim().split("\\s+", 2);
            employee.setFirstName(parts[0]);
            employee.setLastName(parts.length > 1 ? parts[1] : parts[0]);
        }
        if (fields.containsKey("Card")) {
            employee.setCardNumber(fields.get("Card"));
        }
        if (fields.containsKey("Pri")) {
            employee.setPrivilege(parseIntSafe(fields.get("Pri"), 0));
        }
        if (fields.containsKey("Grp")) {
            employee.setAccessGroup(parseIntSafe(fields.get("Grp"), 1));
        }
        employeRepository.save(employee);
    }

    private void markBiometricFlag(String keyValueTabLine, boolean face, boolean fingerprint) {
        Map<String, String> fields = parseTabKeyValue(keyValueTabLine);
        String pin = fields.get("PIN");
        if (pin == null || pin.isBlank()) {
            return;
        }
        employeRepository.findByDevicePin(pin).ifPresent(emp -> {
            if (face) {
                emp.setHasFace(true);
            }
            if (fingerprint) {
                emp.setHasFingerprint(true);
            }
            employeRepository.save(emp);
        });
    }

    private DeviceEntity getOrRegisterDevice(String sn, String clientIp, String pushVersion) {
        DeviceEntity device = deviceRepository.findBySerialNumber(sn).orElseGet(() -> {
            DeviceEntity d = new DeviceEntity();
            d.setSerialNumber(sn);
            d.setName("SenseFace 3A - " + sn);
            d.setModel("ZKTeco SenseFace 3A");
            d.setTimezoneId(defaultTimezone);
            d.setIsActive(true);
            return d;
        });
        device.setLastHeartbeatAt(Instant.now());
        if (clientIp != null && !clientIp.isBlank()) {
            device.setIpAddress(clientIp);
        }
        if (pushVersion != null && !pushVersion.isBlank()) {
            device.setPushVersion(pushVersion);
        }
        return deviceRepository.save(device);
    }

    private ZoneId resolveZoneId(String timezoneId) {
        try {
            return ZoneId.of(timezoneId != null && !timezoneId.isBlank() ? timezoneId : defaultTimezone);
        } catch (Exception ex) {
            return ZoneId.of(defaultTimezone);
        }
    }

    private int resolveZoneOffsetHours(String timezoneId) {
        ZoneId zoneId = resolveZoneId(timezoneId);
        return zoneId.getRules().getOffset(Instant.now()).getTotalSeconds() / 3600;
    }

    private String safeStamp(String stamp) {
        return stamp == null || stamp.isBlank() ? "None" : stamp;
    }

    private Map<String, String> parseTabKeyValue(String line) {
        Map<String, String> map = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (String token : line.split("\t")) {
            int idx = token.indexOf('=');
            if (idx > 0) {
                map.put(token.substring(0, idx).trim(), token.substring(idx + 1).trim());
            }
        }
        return map;
    }

    private Map<String, String> parseQueryLikeLine(String line) {
        Map<String, String> map = new HashMap<>();
        for (String token : line.split("&")) {
            int idx = token.indexOf('=');
            if (idx > 0) {
                map.put(token.substring(0, idx).trim(), token.substring(idx + 1).trim());
            }
        }
        return map;
    }

    private int parseIntSafe(String raw, int fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }
}

