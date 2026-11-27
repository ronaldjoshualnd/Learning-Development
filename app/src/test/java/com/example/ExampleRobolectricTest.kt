package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.OwnerMenuSection
import com.example.data.model.RolePermissions
import com.example.data.model.StaffProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("KITCHEN LEARNING", appName)
  }

  @Test
  fun `owner role permissions grant full access across all owner control menus`() {
    val ownerPerms = RolePermissions.fullOwner()
    assertTrue(ownerPerms.hasAnyControlAccess())
    OwnerMenuSection.entries.forEach { section ->
      assertTrue("OWNER must have access to ${section.name}", ownerPerms.hasPermission(section.permKey))
    }
  }

  @Test
  fun `staff role permissions block all owner control access`() {
    val staffPerms = RolePermissions.defaultForRole("STAFF")
    assertFalse(staffPerms.hasAnyControlAccess())
    OwnerMenuSection.entries.forEach { section ->
      assertFalse("STAFF must not have access to ${section.name}", staffPerms.hasPermission(section.permKey))
    }
  }

  @Test
  fun `admin role cannot modify roles permissions design or backup restore by default`() {
    val adminPerms = RolePermissions.defaultForRole("ADMIN")
    assertTrue(adminPerms.hasAnyControlAccess())
    assertTrue(adminPerms.hasPermission("usersCrud"))
    assertTrue(adminPerms.hasPermission("outletsCrud"))
    assertTrue(adminPerms.hasPermission("modulesCrud"))
    assertTrue(adminPerms.hasPermission("quizzesCrud"))
    assertTrue(adminPerms.hasPermission("reportsView"))
    assertTrue(adminPerms.hasPermission("auditLogView"))
    assertFalse(adminPerms.hasPermission("designConfig"))
    assertFalse(adminPerms.hasPermission("rolesCrud"))
    assertFalse(adminPerms.hasPermission("permissionsConfig"))
    assertFalse(adminPerms.hasPermission("backupRestore"))
    assertFalse(adminPerms.hasPermission("systemSettings"))
  }

  @Test
  fun `staff profile default rbac values match security rules`() {
    val profile = StaffProfile()
    assertEquals("STAFF", profile.role)
    assertEquals("ACTIVE", profile.accountStatus)
    assertEquals("Kitchen", profile.department)
    assertEquals("outlet_pusat", profile.outletId)
  }
}
