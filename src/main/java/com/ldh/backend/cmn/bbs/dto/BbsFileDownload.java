package com.ldh.backend.cmn.bbs.dto;

import java.nio.file.Path;

/** 내려줄 첨부파일. */
public record BbsFileDownload(String fileName, Path path) {
}
