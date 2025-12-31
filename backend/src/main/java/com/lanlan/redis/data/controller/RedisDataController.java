package com.lanlan.redis.data.controller;

import com.lanlan.redis.common.response.Result;
import com.lanlan.redis.data.dto.KeyInfoResponse;
import com.lanlan.redis.data.dto.KeyTreeNode;
import com.lanlan.redis.data.dto.KeyValueResponse;
import com.lanlan.redis.data.service.RedisDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Redis数据操作控制器
 *
 * @author lanlan
 */
@RestController
@RequestMapping("/redis/data")
public class RedisDataController {

    @Autowired
    private RedisDataService redisDataService;

    /**
     * 扫描Key
     */
    @GetMapping("/scan")
    @PreAuthorize("hasAuthority('redis:data:query')")
    public Result<Map<String, Object>> scanKeys(@RequestParam Long instanceId,
                                                 @RequestParam(required = false, defaultValue = "*") String pattern,
                                                 @RequestParam(required = false, defaultValue = "0") String cursor,
                                                 @RequestParam(required = false, defaultValue = "100") Integer count) {
        Map<String, Object> result = redisDataService.scanKeys(instanceId, pattern, cursor, count);
        return Result.success(result);
    }

    /**
     * 获取Key树形结构
     */
    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('redis:data:query')")
    public Result<List<KeyTreeNode>> getKeyTree(@RequestParam Long instanceId,
                                                 @RequestParam(required = false, defaultValue = "*") String pattern,
                                                 @RequestParam(required = false, defaultValue = ":") String separator) {
        List<KeyTreeNode> tree = redisDataService.getKeyTree(instanceId, pattern, separator);
        return Result.success(tree);
    }

    /**
     * 获取Key信息
     */
    @GetMapping("/key/info")
    @PreAuthorize("hasAuthority('redis:data:query')")
    public Result<KeyInfoResponse> getKeyInfo(@RequestParam Long instanceId,
                                               @RequestParam String key) {
        KeyInfoResponse info = redisDataService.getKeyInfo(instanceId, key);
        return Result.success(info);
    }

    /**
     * 获取Key值
     */
    @GetMapping("/key/value")
    @PreAuthorize("hasAuthority('redis:data:query')")
    public Result<KeyValueResponse> getKeyValue(@RequestParam Long instanceId,
                                                 @RequestParam String key) {
        KeyValueResponse value = redisDataService.getKeyValue(instanceId, key);
        return Result.success(value);
    }

    /**
     * 删除Key
     */
    @DeleteMapping("/key")
    @PreAuthorize("hasAuthority('redis:data:delete')")
    public Result<Long> deleteKeys(@RequestParam Long instanceId,
                                    @RequestBody List<String> keys) {
        Long count = redisDataService.deleteKeys(instanceId, keys);
        return Result.success("删除成功", count);
    }

    /**
     * 重命名Key
     */
    @PutMapping("/key/rename")
    @PreAuthorize("hasAuthority('redis:data:edit')")
    public Result<String> renameKey(@RequestParam Long instanceId,
                                   @RequestParam String oldKey,
                                   @RequestParam String newKey) {
        redisDataService.renameKey(instanceId, oldKey, newKey);
        return Result.success("重命名成功");
    }

    /**
     * 设置TTL
     */
    @PutMapping("/key/expire")
    @PreAuthorize("hasAuthority('redis:data:edit')")
    public Result<String> setExpire(@RequestParam Long instanceId,
                                   @RequestParam String key,
                                   @RequestParam Long seconds) {
        redisDataService.setExpire(instanceId, key, seconds);
        return Result.success("设置成功");
    }

    /**
     * 移除TTL
     */
    @PutMapping("/key/persist")
    @PreAuthorize("hasAuthority('redis:data:edit')")
    public Result<String> persist(@RequestParam Long instanceId,
                                 @RequestParam String key) {
        redisDataService.persist(instanceId, key);
        return Result.success("移除成功");
    }

    // ========== String类型操作 ==========

    /**
     * 获取String值
     */
    @GetMapping("/string")
    @PreAuthorize("hasAuthority('redis:data:query')")
    public Result<String> getString(@RequestParam Long instanceId,
                                     @RequestParam String key) {
        String value = redisDataService.getString(instanceId, key);
        return Result.success(value);
    }

    /**
     * 设置String值
     */
    @PostMapping("/string")
    @PreAuthorize("hasAuthority('redis:data:edit')")
    public Result<String> setString(@RequestParam Long instanceId,
                                   @RequestParam String key,
                                   @RequestParam String value,
                                   @RequestParam(required = false) Long ttl) {
        redisDataService.setString(instanceId, key, value, ttl);
        return Result.success("设置成功");
    }

    // ========== Hash类型操作 ==========

    /**
     * 获取Hash所有字段
     */
    @GetMapping("/hash/all")
    @PreAuthorize("hasAuthority('redis:data:query')")
    public Result<Map<String, String>> getHashAll(@RequestParam Long instanceId,
                                                   @RequestParam String key) {
        Map<String, String> value = redisDataService.getHashAll(instanceId, key);
        return Result.success(value);
    }

    /**
     * 获取Hash字段值
     */
    @GetMapping("/hash/field")
    @PreAuthorize("hasAuthority('redis:data:query')")
    public Result<String> getHashField(@RequestParam Long instanceId,
                                        @RequestParam String key,
                                        @RequestParam String field) {
        String value = redisDataService.getHashField(instanceId, key, field);
        return Result.success(value);
    }

    /**
     * 设置Hash字段
     */
    @PostMapping("/hash/field")
    @PreAuthorize("hasAuthority('redis:data:edit')")
    public Result<String> setHashField(@RequestParam Long instanceId,
                                      @RequestParam String key,
                                      @RequestParam String field,
                                      @RequestParam String value) {
        redisDataService.setHashField(instanceId, key, field, value);
        return Result.success("设置成功");
    }

    /**
     * 删除Hash字段
     */
    @DeleteMapping("/hash/field")
    @PreAuthorize("hasAuthority('redis:data:delete')")
    public Result<Long> deleteHashFields(@RequestParam Long instanceId,
                                          @RequestParam String key,
                                          @RequestBody List<String> fields) {
        Long count = redisDataService.deleteHashFields(instanceId, key, fields);
        return Result.success("删除成功", count);
    }

    // ========== List类型操作 ==========

    /**
     * 获取List元素
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('redis:data:query')")
    public Result<List<String>> getList(@RequestParam Long instanceId,
                                         @RequestParam String key,
                                         @RequestParam(defaultValue = "0") Long start,
                                         @RequestParam(defaultValue = "-1") Long end) {
        List<String> value = redisDataService.getList(instanceId, key, start, end);
        return Result.success(value);
    }

    /**
     * 从左侧插入元素
     */
    @PostMapping("/list/lpush")
    @PreAuthorize("hasAuthority('redis:data:edit')")
    public Result<String> lpush(@RequestParam Long instanceId,
                               @RequestParam String key,
                               @RequestBody List<String> values) {
        redisDataService.lpush(instanceId, key, values.toArray(new String[0]));
        return Result.success("插入成功");
    }

    /**
     * 从右侧插入元素
     */
    @PostMapping("/list/rpush")
    @PreAuthorize("hasAuthority('redis:data:edit')")
    public Result<String> rpush(@RequestParam Long instanceId,
                               @RequestParam String key,
                               @RequestBody List<String> values) {
        redisDataService.rpush(instanceId, key, values.toArray(new String[0]));
        return Result.success("插入成功");
    }

    // ========== Set类型操作 ==========

    /**
     * 获取Set成员
     */
    @GetMapping("/set")
    @PreAuthorize("hasAuthority('redis:data:query')")
    public Result<List<String>> getSetMembers(@RequestParam Long instanceId,
                                               @RequestParam String key) {
        List<String> value = redisDataService.getSetMembers(instanceId, key);
        return Result.success(value);
    }

    /**
     * 添加Set成员
     */
    @PostMapping("/set")
    @PreAuthorize("hasAuthority('redis:data:edit')")
    public Result<Long> addSetMembers(@RequestParam Long instanceId,
                                       @RequestParam String key,
                                       @RequestBody List<String> members) {
        Long count = redisDataService.addSetMembers(instanceId, key, members.toArray(new String[0]));
        return Result.success("添加成功", count);
    }

    /**
     * 移除Set成员
     */
    @DeleteMapping("/set")
    @PreAuthorize("hasAuthority('redis:data:delete')")
    public Result<Long> removeSetMembers(@RequestParam Long instanceId,
                                          @RequestParam String key,
                                          @RequestBody List<String> members) {
        Long count = redisDataService.removeSetMembers(instanceId, key, members.toArray(new String[0]));
        return Result.success("移除成功", count);
    }

    // ========== ZSet类型操作 ==========

    /**
     * 获取ZSet成员（按排名范围）
     */
    @GetMapping("/zset")
    @PreAuthorize("hasAuthority('redis:data:query')")
    public Result<Map<String, Double>> getZSetMembers(@RequestParam Long instanceId,
                                                       @RequestParam String key,
                                                       @RequestParam(defaultValue = "0") Long start,
                                                       @RequestParam(defaultValue = "-1") Long end) {
        Map<String, Double> value = redisDataService.getZSetMembersByRank(instanceId, key, start, end);
        return Result.success(value);
    }

    /**
     * 添加ZSet成员
     */
    @PostMapping("/zset")
    @PreAuthorize("hasAuthority('redis:data:edit')")
    public Result<Long> addZSetMembers(@RequestParam Long instanceId,
                                        @RequestParam String key,
                                        @RequestBody Map<String, Double> members) {
        Long count = redisDataService.addZSetMembers(instanceId, key, members);
        return Result.success("添加成功", count);
    }

    /**
     * 移除ZSet成员
     */
    @DeleteMapping("/zset")
    @PreAuthorize("hasAuthority('redis:data:delete')")
    public Result<Long> removeZSetMembers(@RequestParam Long instanceId,
                                           @RequestParam String key,
                                           @RequestBody List<String> members) {
        Long count = redisDataService.removeZSetMembers(instanceId, key, members.toArray(new String[0]));
        return Result.success("移除成功", count);
    }
}

