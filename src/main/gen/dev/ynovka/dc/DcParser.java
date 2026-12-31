// This is a generated file. Not intended for manual editing.
package dev.ynovka.dc;

import com.intellij.lang.PsiBuilder;
import com.intellij.lang.PsiBuilder.Marker;
import static dev.ynovka.dc.DcTypes.*;
import static com.intellij.lang.parser.GeneratedParserUtilBase.*;
import com.intellij.psi.tree.IElementType;
import com.intellij.lang.ASTNode;
import com.intellij.psi.tree.TokenSet;
import com.intellij.lang.PsiParser;
import com.intellij.lang.LightPsiParser;

@SuppressWarnings({"SimplifiableIfStatement", "UnusedAssignment"})
public class DcParser implements PsiParser, LightPsiParser {

  public ASTNode parse(IElementType root_, PsiBuilder builder_) {
    parseLight(root_, builder_);
    return builder_.getTreeBuilt();
  }

  public void parseLight(IElementType root_, PsiBuilder builder_) {
    boolean result_;
    builder_ = adapt_builder_(root_, builder_, this, null);
    Marker marker_ = enter_section_(builder_, 0, _COLLAPSE_, null);
    result_ = parse_root_(root_, builder_);
    exit_section_(builder_, 0, marker_, root_, result_, true, TRUE_CONDITION);
  }

  protected boolean parse_root_(IElementType root_, PsiBuilder builder_) {
    return parse_root_(root_, builder_, 0);
  }

  static boolean parse_root_(IElementType root_, PsiBuilder builder_, int level_) {
    return file(builder_, level_ + 1);
  }

  /* ********************************************************** */
  // named_argument | value
  public static boolean argument(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "argument")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, ARGUMENT, "<argument>");
    result_ = named_argument(builder_, level_ + 1);
    if (!result_) result_ = value(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  /* ********************************************************** */
  // LP (argument (COMMA argument)* COMMA?)? RP
  public static boolean arguments(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "arguments")) return false;
    if (!nextTokenIs(builder_, LP)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, ARGUMENTS, null);
    result_ = consumeToken(builder_, LP);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, arguments_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RP) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // (argument (COMMA argument)* COMMA?)?
  private static boolean arguments_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "arguments_1")) return false;
    arguments_1_0(builder_, level_ + 1);
    return true;
  }

  // argument (COMMA argument)* COMMA?
  private static boolean arguments_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "arguments_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = argument(builder_, level_ + 1);
    result_ = result_ && arguments_1_0_1(builder_, level_ + 1);
    result_ = result_ && arguments_1_0_2(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // (COMMA argument)*
  private static boolean arguments_1_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "arguments_1_0_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!arguments_1_0_1_0(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "arguments_1_0_1", pos_)) break;
    }
    return true;
  }

  // COMMA argument
  private static boolean arguments_1_0_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "arguments_1_0_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    result_ = result_ && argument(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // COMMA?
  private static boolean arguments_1_0_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "arguments_1_0_2")) return false;
    consumeToken(builder_, COMMA);
    return true;
  }

  /* ********************************************************** */
  // LS values? RS
  public static boolean array(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "array")) return false;
    if (!nextTokenIs(builder_, LS)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, ARRAY, null);
    result_ = consumeToken(builder_, LS);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, array_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RS) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // values?
  private static boolean array_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "array_1")) return false;
    values(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // LB (loop | conditional | call)* RB
  public static boolean block(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "block")) return false;
    if (!nextTokenIs(builder_, LB)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, BLOCK, null);
    result_ = consumeToken(builder_, LB);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, block_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RB) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // (loop | conditional | call)*
  private static boolean block_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "block_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!block_1_0(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "block_1", pos_)) break;
    }
    return true;
  }

  // loop | conditional | call
  private static boolean block_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "block_1_0")) return false;
    boolean result_;
    result_ = loop(builder_, level_ + 1);
    if (!result_) result_ = conditional(builder_, level_ + 1);
    if (!result_) result_ = call(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // IDENT (arguments block? | block)
  public static boolean call(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "call")) return false;
    if (!nextTokenIs(builder_, IDENT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, CALL, null);
    result_ = consumeToken(builder_, IDENT);
    pinned_ = result_; // pin = 1
    result_ = result_ && call_1(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // arguments block? | block
  private static boolean call_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "call_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = call_1_0(builder_, level_ + 1);
    if (!result_) result_ = block(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // arguments block?
  private static boolean call_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "call_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = arguments(builder_, level_ + 1);
    result_ = result_ && call_1_0_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // block?
  private static boolean call_1_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "call_1_0_1")) return false;
    block(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // (LT EQ? | GT EQ? | EQ EQ | BANG EQ) value
  public static boolean comparison(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "comparison")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, COMPARISON, "<comparison>");
    result_ = comparison_0(builder_, level_ + 1);
    result_ = result_ && value(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // LT EQ? | GT EQ? | EQ EQ | BANG EQ
  private static boolean comparison_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "comparison_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = comparison_0_0(builder_, level_ + 1);
    if (!result_) result_ = comparison_0_1(builder_, level_ + 1);
    if (!result_) result_ = parseTokens(builder_, 0, EQ, EQ);
    if (!result_) result_ = parseTokens(builder_, 0, BANG, EQ);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // LT EQ?
  private static boolean comparison_0_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "comparison_0_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, LT);
    result_ = result_ && comparison_0_0_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // EQ?
  private static boolean comparison_0_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "comparison_0_0_1")) return false;
    consumeToken(builder_, EQ);
    return true;
  }

  // GT EQ?
  private static boolean comparison_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "comparison_0_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, GT);
    result_ = result_ && comparison_0_1_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // EQ?
  private static boolean comparison_0_1_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "comparison_0_1_1")) return false;
    consumeToken(builder_, EQ);
    return true;
  }

  /* ********************************************************** */
  // IF BANG? value comparison? block (ELSE block)?
  public static boolean conditional(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "conditional")) return false;
    if (!nextTokenIs(builder_, IF)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, CONDITIONAL, null);
    result_ = consumeToken(builder_, IF);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, conditional_1(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, value(builder_, level_ + 1)) && result_;
    result_ = pinned_ && report_error_(builder_, conditional_3(builder_, level_ + 1)) && result_;
    result_ = pinned_ && report_error_(builder_, block(builder_, level_ + 1)) && result_;
    result_ = pinned_ && conditional_5(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // BANG?
  private static boolean conditional_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "conditional_1")) return false;
    consumeToken(builder_, BANG);
    return true;
  }

  // comparison?
  private static boolean conditional_3(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "conditional_3")) return false;
    comparison(builder_, level_ + 1);
    return true;
  }

  // (ELSE block)?
  private static boolean conditional_5(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "conditional_5")) return false;
    conditional_5_0(builder_, level_ + 1);
    return true;
  }

  // ELSE block
  private static boolean conditional_5_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "conditional_5_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, ELSE);
    result_ = result_ && block(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // CONST IDENT (COLON type_name)? EQ value
  public static boolean constant_decl(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "constant_decl")) return false;
    if (!nextTokenIs(builder_, CONST)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, CONSTANT_DECL, null);
    result_ = consumeTokens(builder_, 1, CONST, IDENT);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, constant_decl_2(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, consumeToken(builder_, EQ)) && result_;
    result_ = pinned_ && value(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // (COLON type_name)?
  private static boolean constant_decl_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "constant_decl_2")) return false;
    constant_decl_2_0(builder_, level_ + 1);
    return true;
  }

  // COLON type_name
  private static boolean constant_decl_2_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "constant_decl_2_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COLON);
    result_ = result_ && type_name(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // (MESSAGE | MODAL | COMPONENT) IDENT parameters? block
  public static boolean declaration(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "declaration")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, DECLARATION, "<declaration>");
    result_ = declaration_0(builder_, level_ + 1);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, consumeToken(builder_, IDENT));
    result_ = pinned_ && report_error_(builder_, declaration_2(builder_, level_ + 1)) && result_;
    result_ = pinned_ && block(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // MESSAGE | MODAL | COMPONENT
  private static boolean declaration_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "declaration_0")) return false;
    boolean result_;
    result_ = consumeToken(builder_, MESSAGE);
    if (!result_) result_ = consumeToken(builder_, MODAL);
    if (!result_) result_ = consumeToken(builder_, COMPONENT);
    return result_;
  }

  // parameters?
  private static boolean declaration_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "declaration_2")) return false;
    parameters(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // import_decl* (declaration | constant_decl | structure)*
  static boolean file(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "file")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = file_0(builder_, level_ + 1);
    result_ = result_ && file_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // import_decl*
  private static boolean file_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "file_0")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!import_decl(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "file_0", pos_)) break;
    }
    return true;
  }

  // (declaration | constant_decl | structure)*
  private static boolean file_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "file_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!file_1_0(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "file_1", pos_)) break;
    }
    return true;
  }

  // declaration | constant_decl | structure
  private static boolean file_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "file_1_0")) return false;
    boolean result_;
    result_ = declaration(builder_, level_ + 1);
    if (!result_) result_ = constant_decl(builder_, level_ + 1);
    if (!result_) result_ = structure(builder_, level_ + 1);
    return result_;
  }

  /* ********************************************************** */
  // LP values? RP
  public static boolean function_args(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "function_args")) return false;
    if (!nextTokenIs(builder_, LP)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, FUNCTION_ARGS, null);
    result_ = consumeToken(builder_, LP);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, function_args_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RP) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // values?
  private static boolean function_args_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "function_args_1")) return false;
    values(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // 'import' LB IDENT (COMMA IDENT)* RB 'from' STRING
  public static boolean import_decl(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "import_decl")) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, IMPORT_DECL, "<import decl>");
    result_ = consumeToken(builder_, "import");
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, consumeTokens(builder_, -1, LB, IDENT));
    result_ = pinned_ && report_error_(builder_, import_decl_3(builder_, level_ + 1)) && result_;
    result_ = pinned_ && report_error_(builder_, consumeToken(builder_, RB)) && result_;
    result_ = pinned_ && report_error_(builder_, consumeToken(builder_, "from")) && result_;
    result_ = pinned_ && consumeToken(builder_, STRING) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // (COMMA IDENT)*
  private static boolean import_decl_3(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "import_decl_3")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!import_decl_3_0(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "import_decl_3", pos_)) break;
    }
    return true;
  }

  // COMMA IDENT
  private static boolean import_decl_3_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "import_decl_3_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokens(builder_, 0, COMMA, IDENT);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // EQ value
  static boolean initializer(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "initializer")) return false;
    if (!nextTokenIs(builder_, EQ)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeToken(builder_, EQ);
    pinned_ = result_; // pin = 1
    result_ = result_ && value(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // FOR IDENT (COMMA IDENT)? IN value block (ELSE block)?
  public static boolean loop(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "loop")) return false;
    if (!nextTokenIs(builder_, FOR)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, LOOP, null);
    result_ = consumeTokens(builder_, 1, FOR, IDENT);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, loop_2(builder_, level_ + 1));
    result_ = pinned_ && report_error_(builder_, consumeToken(builder_, IN)) && result_;
    result_ = pinned_ && report_error_(builder_, value(builder_, level_ + 1)) && result_;
    result_ = pinned_ && report_error_(builder_, block(builder_, level_ + 1)) && result_;
    result_ = pinned_ && loop_6(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // (COMMA IDENT)?
  private static boolean loop_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "loop_2")) return false;
    loop_2_0(builder_, level_ + 1);
    return true;
  }

  // COMMA IDENT
  private static boolean loop_2_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "loop_2_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokens(builder_, 0, COMMA, IDENT);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // (ELSE block)?
  private static boolean loop_6(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "loop_6")) return false;
    loop_6_0(builder_, level_ + 1);
    return true;
  }

  // ELSE block
  private static boolean loop_6_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "loop_6_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, ELSE);
    result_ = result_ && block(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // IDENT COLON type_name COMMA?
  public static boolean member(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "member")) return false;
    if (!nextTokenIs(builder_, IDENT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, MEMBER, null);
    result_ = consumeTokens(builder_, 1, IDENT, COLON);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, type_name(builder_, level_ + 1));
    result_ = pinned_ && member_3(builder_, level_ + 1) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // COMMA?
  private static boolean member_3(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "member_3")) return false;
    consumeToken(builder_, COMMA);
    return true;
  }

  /* ********************************************************** */
  // IDENT EQ value
  static boolean named_argument(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "named_argument")) return false;
    if (!nextTokenIs(builder_, IDENT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_);
    result_ = consumeTokens(builder_, 2, IDENT, EQ);
    pinned_ = result_; // pin = 2
    result_ = result_ && value(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  /* ********************************************************** */
  // IDENT (COLON type_name initializer? | initializer)
  public static boolean parameter(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "parameter")) return false;
    if (!nextTokenIs(builder_, IDENT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, PARAMETER, null);
    result_ = consumeToken(builder_, IDENT);
    pinned_ = result_; // pin = 1
    result_ = result_ && parameter_1(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // COLON type_name initializer? | initializer
  private static boolean parameter_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "parameter_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = parameter_1_0(builder_, level_ + 1);
    if (!result_) result_ = initializer(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // COLON type_name initializer?
  private static boolean parameter_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "parameter_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COLON);
    result_ = result_ && type_name(builder_, level_ + 1);
    result_ = result_ && parameter_1_0_2(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // initializer?
  private static boolean parameter_1_0_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "parameter_1_0_2")) return false;
    initializer(builder_, level_ + 1);
    return true;
  }

  /* ********************************************************** */
  // LP (parameter (COMMA parameter)* COMMA?)? RP
  public static boolean parameters(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "parameters")) return false;
    if (!nextTokenIs(builder_, LP)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, PARAMETERS, null);
    result_ = consumeToken(builder_, LP);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, parameters_1(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RP) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // (parameter (COMMA parameter)* COMMA?)?
  private static boolean parameters_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "parameters_1")) return false;
    parameters_1_0(builder_, level_ + 1);
    return true;
  }

  // parameter (COMMA parameter)* COMMA?
  private static boolean parameters_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "parameters_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = parameter(builder_, level_ + 1);
    result_ = result_ && parameters_1_0_1(builder_, level_ + 1);
    result_ = result_ && parameters_1_0_2(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // (COMMA parameter)*
  private static boolean parameters_1_0_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "parameters_1_0_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!parameters_1_0_1_0(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "parameters_1_0_1", pos_)) break;
    }
    return true;
  }

  // COMMA parameter
  private static boolean parameters_1_0_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "parameters_1_0_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    result_ = result_ && parameter(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // COMMA?
  private static boolean parameters_1_0_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "parameters_1_0_2")) return false;
    consumeToken(builder_, COMMA);
    return true;
  }

  /* ********************************************************** */
  // STRUCT IDENT LB member* RB
  public static boolean structure(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "structure")) return false;
    if (!nextTokenIs(builder_, STRUCT)) return false;
    boolean result_, pinned_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, STRUCTURE, null);
    result_ = consumeTokens(builder_, 1, STRUCT, IDENT, LB);
    pinned_ = result_; // pin = 1
    result_ = result_ && report_error_(builder_, structure_3(builder_, level_ + 1));
    result_ = pinned_ && consumeToken(builder_, RB) && result_;
    exit_section_(builder_, level_, marker_, result_, pinned_, null);
    return result_ || pinned_;
  }

  // member*
  private static boolean structure_3(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "structure_3")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!member(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "structure_3", pos_)) break;
    }
    return true;
  }

  /* ********************************************************** */
  // IDENT (LT type_name GT)?
  public static boolean type_name(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "type_name")) return false;
    if (!nextTokenIs(builder_, IDENT)) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, IDENT);
    result_ = result_ && type_name_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, TYPE_NAME, result_);
    return result_;
  }

  // (LT type_name GT)?
  private static boolean type_name_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "type_name_1")) return false;
    type_name_1_0(builder_, level_ + 1);
    return true;
  }

  // LT type_name GT
  private static boolean type_name_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "type_name_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, LT);
    result_ = result_ && type_name(builder_, level_ + 1);
    result_ = result_ && consumeToken(builder_, GT);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // STRING | NUMBER | IDENT (function_args | (DOT IDENT)*) | array
  public static boolean value(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "value")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_, level_, _NONE_, VALUE, "<value>");
    result_ = consumeToken(builder_, STRING);
    if (!result_) result_ = consumeToken(builder_, NUMBER);
    if (!result_) result_ = value_2(builder_, level_ + 1);
    if (!result_) result_ = array(builder_, level_ + 1);
    exit_section_(builder_, level_, marker_, result_, false, null);
    return result_;
  }

  // IDENT (function_args | (DOT IDENT)*)
  private static boolean value_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "value_2")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, IDENT);
    result_ = result_ && value_2_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // function_args | (DOT IDENT)*
  private static boolean value_2_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "value_2_1")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = function_args(builder_, level_ + 1);
    if (!result_) result_ = value_2_1_1(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // (DOT IDENT)*
  private static boolean value_2_1_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "value_2_1_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!value_2_1_1_0(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "value_2_1_1", pos_)) break;
    }
    return true;
  }

  // DOT IDENT
  private static boolean value_2_1_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "value_2_1_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeTokens(builder_, 0, DOT, IDENT);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  /* ********************************************************** */
  // value (COMMA value)* COMMA?
  static boolean values(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "values")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = value(builder_, level_ + 1);
    result_ = result_ && values_1(builder_, level_ + 1);
    result_ = result_ && values_2(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // (COMMA value)*
  private static boolean values_1(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "values_1")) return false;
    while (true) {
      int pos_ = current_position_(builder_);
      if (!values_1_0(builder_, level_ + 1)) break;
      if (!empty_element_parsed_guard_(builder_, "values_1", pos_)) break;
    }
    return true;
  }

  // COMMA value
  private static boolean values_1_0(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "values_1_0")) return false;
    boolean result_;
    Marker marker_ = enter_section_(builder_);
    result_ = consumeToken(builder_, COMMA);
    result_ = result_ && value(builder_, level_ + 1);
    exit_section_(builder_, marker_, null, result_);
    return result_;
  }

  // COMMA?
  private static boolean values_2(PsiBuilder builder_, int level_) {
    if (!recursion_guard_(builder_, level_, "values_2")) return false;
    consumeToken(builder_, COMMA);
    return true;
  }

}
